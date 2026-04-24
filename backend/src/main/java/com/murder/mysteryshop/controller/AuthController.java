package com.murder.mysteryshop.controller;

import cn.hutool.crypto.digest.DigestUtil;
import com.murder.mysteryshop.common.Result;
import com.murder.mysteryshop.entity.Menu;
import com.murder.mysteryshop.entity.Role;
import com.murder.mysteryshop.entity.User;
import com.murder.mysteryshop.repository.*;
import com.murder.mysteryshop.security.JwtTokenUtil;
import com.murder.mysteryshop.security.UserDetailsImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Tag(name = "认证管理", description = "登录认证相关接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private RoleMenuRepository roleMenuRepository;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @PostConstruct
    public void init() {
        if (!roleRepository.existsByRoleCode("admin")) {
            initRoleAndMenu();
        }
        if (!userRepository.existsByUsername("admin")) {
            initAdminUser();
        }
    }

    private void initRoleAndMenu() {
        Role adminRole = new Role();
        adminRole.setRoleCode("admin");
        adminRole.setRoleName("超级管理员");
        adminRole.setDescription("拥有系统所有权限");
        adminRole = roleRepository.save(adminRole);

        Role userRole = new Role();
        userRole.setRoleCode("user");
        userRole.setRoleName("普通用户");
        userRole.setDescription("普通操作权限");
        userRole = roleRepository.save(userRole);

        List<Menu> menus = Arrays.asList(
            createMenu(null, "首页看板", "dashboard", "/dashboard", "Odometer", 1, "dashboard:view"),
            createMenu(null, "剧本管理", "scripts", "/scripts", "Document", 2, "scripts:view,scripts:add,scripts:edit,scripts:delete"),
            createMenu(null, "场次管理", "sessions", "/sessions", "Clock", 3, "sessions:view,sessions:add,sessions:edit,sessions:delete"),
            createMenu(null, "预约管理", "bookings", "/bookings", "Calendar", 4, "bookings:view,bookings:add,bookings:edit,bookings:delete"),
            createMenu(null, "会员管理", "members", "/members", "User", 5, "members:view,members:add,members:edit,members:delete"),
            createMenu(null, "订单管理", "orders", "/orders", "Ticket", 6, "orders:view,orders:add,orders:edit,orders:delete"),
            createMenu(null, "系统管理", "system", "/system", "Setting", 7, null)
        );
        
        menus = menuRepository.saveAll(menus);
        
        Menu systemMenu = menus.stream()
                .filter(m -> "system".equals(m.getMenuCode()))
                .findFirst()
                .orElse(null);
        
        if (systemMenu != null) {
            List<Menu> systemMenus = Arrays.asList(
                createMenu(systemMenu.getId(), "用户管理", "users", "/users", "UserFilled", 1, "users:view,users:add,users:edit,users:delete,users:role,users:resetpwd"),
                createMenu(systemMenu.getId(), "角色管理", "roles", "/roles", "Key", 2, "roles:view,roles:add,roles:edit,roles:delete"),
                createMenu(systemMenu.getId(), "菜单管理", "menus", "/menus", "Menu", 3, "menus:view,menus:add,menus:edit,menus:delete")
            );
            systemMenus = menuRepository.saveAll(systemMenus);
            menus.addAll(systemMenus);
        }

        List<Long> allMenuIds = menus.stream().map(Menu::getId).collect(Collectors.toList());
        for (Long menuId : allMenuIds) {
            RoleMenu roleMenu = new RoleMenu();
            roleMenu.setRoleId(adminRole.getId());
            roleMenu.setMenuId(menuId);
            roleMenuRepository.save(roleMenu);
        }
    }

    private Menu createMenu(Long parentId, String menuName, String menuCode, String path, String icon, int sort, String permission) {
        Menu menu = new Menu();
        menu.setParentId(parentId);
        menu.setMenuName(menuName);
        menu.setMenuCode(menuCode);
        menu.setPath(path);
        menu.setIcon(icon);
        menu.setSort(sort);
        menu.setType(parentId == null ? 1 : 2);
        menu.setPermission(permission);
        menu.setStatus(1);
        return menu;
    }

    private void initAdminUser() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(DigestUtil.md5Hex("123456"));
        admin.setRealName("超级管理员");
        admin.setRole("admin");
        admin.setStatus(1);
        admin = userRepository.save(admin);

        Role adminRole = roleRepository.findByRoleCode("admin").orElse(null);
        if (adminRole != null) {
            var userRole = new com.murder.mysteryshop.entity.UserRole();
            userRole.setUserId(admin.getId());
            userRole.setRoleId(adminRole.getId());
            userRoleRepository.save(userRole);
        }
    }

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        User user = userOpt.get();
        if (!DigestUtil.md5Hex(request.getPassword()).equals(user.getPassword())) {
            return Result.error("密码错误");
        }
        
        if (user.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }
        
        String role = determineUserRole(user);
        String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), role);
        String refreshToken = jwtTokenUtil.generateRefreshToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", role);
        result.put("token", token);
        result.put("refreshToken", refreshToken);
        
        log.info("用户 {} 登录成功", user.getUsername());
        return Result.success("登录成功", result);
    }

    private String determineUserRole(User user) {
        List<Long> roleIds = userRoleRepository.findRoleIdsByUserId(user.getId());
        if (roleIds.isEmpty()) {
            return user.getRole() != null ? user.getRole() : "user";
        }
        
        for (Long roleId : roleIds) {
            Optional<Role> roleOpt = roleRepository.findById(roleId);
            if (roleOpt.isPresent() && "admin".equals(roleOpt.get().getRoleCode())) {
                return "admin";
            }
        }
        return "user";
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/refresh")
    public Result<Map<String, Object>> refreshToken(@RequestBody RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        if (refreshToken == null || !jwtTokenUtil.validateToken(refreshToken)) {
            return Result.error(401, "刷新令牌无效");
        }
        
        if (!jwtTokenUtil.isRefreshToken(refreshToken)) {
            return Result.error(400, "不是有效的刷新令牌");
        }
        
        Long userId = jwtTokenUtil.getUserIdFromToken(refreshToken);
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Result.error(401, "用户不存在");
        }
        
        User user = userOpt.get();
        String role = determineUserRole(user);
        String newToken = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), role);
        String newRefreshToken = jwtTokenUtil.generateRefreshToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", newToken);
        result.put("refreshToken", newRefreshToken);
        
        return Result.success("刷新成功", result);
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Long userId = userDetails.getUserId();
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        User user = userOpt.get();
        String role = determineUserRole(user);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", role);
        result.put("phone", user.getPhone());
        
        List<Long> roleIds = userRoleRepository.findRoleIdsByUserId(userId);
        List<Map<String, Object>> menus = getMenusByRoleIds(roleIds);
        result.put("menus", menus);
        
        List<String> permissions = getPermissionsByRoleIds(roleIds);
        result.put("permissions", permissions);
        
        return Result.success(result);
    }

    private List<Map<String, Object>> getMenusByRoleIds(List<Long> roleIds) {
        if (roleIds.isEmpty()) {
            return List.of();
        }
        
        List<Long> menuIds = roleMenuRepository.findMenuIdsByRoleIds(roleIds);
        if (menuIds.isEmpty()) {
            return List.of();
        }
        
        List<Menu> menus = menuRepository.findByIdsAndStatus(menuIds);
        
        Map<Long, List<Menu>> menuMap = menus.stream()
                .collect(Collectors.groupingBy(m -> m.getParentId() == null ? 0L : m.getParentId()));
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Menu> parentMenus = menuMap.getOrDefault(0L, List.of()).stream()
                .sorted(Comparator.comparingInt(Menu::getSort))
                .toList();
        
        for (Menu parent : parentMenus) {
            Map<String, Object> parentMap = new LinkedHashMap<>();
            parentMap.put("id", parent.getId());
            parentMap.put("parentId", parent.getParentId());
            parentMap.put("menuName", parent.getMenuName());
            parentMap.put("menuCode", parent.getMenuCode());
            parentMap.put("path", parent.getPath());
            parentMap.put("icon", parent.getIcon());
            parentMap.put("sort", parent.getSort());
            
            List<Menu> children = menuMap.getOrDefault(parent.getId(), List.of()).stream()
                    .sorted(Comparator.comparingInt(Menu::getSort))
                    .toList();
            
            if (!children.isEmpty()) {
                List<Map<String, Object>> childList = new ArrayList<>();
                for (Menu child : children) {
                    Map<String, Object> childMap = new LinkedHashMap<>();
                    childMap.put("id", child.getId());
                    childMap.put("parentId", child.getParentId());
                    childMap.put("menuName", child.getMenuName());
                    childMap.put("menuCode", child.getMenuCode());
                    childMap.put("path", child.getPath());
                    childMap.put("icon", child.getIcon());
                    childMap.put("sort", child.getSort());
                    childList.add(childMap);
                }
                parentMap.put("children", childList);
            }
            
            result.add(parentMap);
        }
        
        return result;
    }

    private List<String> getPermissionsByRoleIds(List<Long> roleIds) {
        if (roleIds.isEmpty()) {
            return List.of();
        }
        
        List<Long> menuIds = roleMenuRepository.findMenuIdsByRoleIds(roleIds);
        if (menuIds.isEmpty()) {
            return List.of();
        }
        
        return menuRepository.findByIdsAndStatus(menuIds).stream()
                .filter(menu -> menu.getPermission() != null && !menu.getPermission().isEmpty())
                .map(menu -> Arrays.asList(menu.getPermission().split(",")))
                .flatMap(List::stream)
                .distinct()
                .toList();
    }

    @Operation(summary = "修改密码")
    @PostMapping("/change-password")
    public Result<Void> changePassword(@RequestBody ChangePasswordRequest request) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Long userId = userDetails.getUserId();
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        User user = userOpt.get();
        String oldPasswordMd5 = DigestUtil.md5Hex(request.getOldPassword());
        if (!oldPasswordMd5.equals(user.getPassword())) {
            return Result.error("原密码错误");
        }
        
        user.setPassword(DigestUtil.md5Hex(request.getNewPassword()));
        userRepository.save(user);
        
        log.info("用户 {} 修改密码成功", user.getUsername());
        return Result.success("修改密码成功");
    }

    @Operation(summary = "登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }

    @Data
    public static class RefreshTokenRequest {
        private String refreshToken;
    }

    @Data
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
    }
}
