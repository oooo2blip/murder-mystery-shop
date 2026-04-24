package com.murder.mysteryshop.controller;

import cn.hutool.crypto.digest.DigestUtil;
import com.murder.mysteryshop.annotation.RequiresPermissions;
import com.murder.mysteryshop.common.PageResult;
import com.murder.mysteryshop.common.Result;
import com.murder.mysteryshop.entity.Role;
import com.murder.mysteryshop.entity.User;
import com.murder.mysteryshop.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.criteria.Predicate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Tag(name = "用户管理", description = "用户管理相关接口")
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Operation(summary = "获取用户列表")
    @GetMapping
    @RequiresPermissions("users:view")
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer status) {
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
        
        Specification<User> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (username != null && !username.isEmpty()) {
                predicates.add(criteriaBuilder.like(root.get("username"), "%" + username + "%"));
            }
            if (realName != null && !realName.isEmpty()) {
                predicates.add(criteriaBuilder.like(root.get("realName"), "%" + realName + "%"));
            }
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        
        Page<User> page = userRepository.findAll(spec, pageable);
        
        List<Map<String, Object>> records = new ArrayList<>();
        for (User user : page.getContent()) {
            Map<String, Object> userMap = new LinkedHashMap<>();
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("realName", user.getRealName());
            userMap.put("phone", user.getPhone());
            userMap.put("role", user.getRole());
            userMap.put("status", user.getStatus());
            userMap.put("createTime", user.getCreateTime());
            
            List<Long> roleIds = userRoleRepository.findRoleIdsByUserId(user.getId());
            userMap.put("roleIds", roleIds);
            
            String roleDisplay = buildRoleDisplay(roleIds, user.getRole());
            userMap.put("roleDisplay", roleDisplay);
            
            records.add(userMap);
        }
        
        PageResult<Map<String, Object>> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(page.getTotalElements());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        
        return Result.success(result);
    }

    private String buildRoleDisplay(List<Long> roleIds, String fallbackRole) {
        if (roleIds == null || roleIds.isEmpty()) {
            if ("admin".equals(fallbackRole)) {
                return "超级管理员";
            }
            return "普通用户";
        }
        
        List<String> roleNames = new ArrayList<>();
        for (Long roleId : roleIds) {
            Optional<Role> roleOpt = roleRepository.findById(roleId);
            roleOpt.ifPresent(role -> roleNames.add(role.getRoleName()));
        }
        
        if (roleNames.isEmpty()) {
            if ("admin".equals(fallbackRole)) {
                return "超级管理员";
            }
            return "普通用户";
        }
        
        return String.join(", ", roleNames);
    }

    private String calculateRoleField(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return "user";
        }
        
        for (Long roleId : roleIds) {
            Optional<Role> roleOpt = roleRepository.findById(roleId);
            if (roleOpt.isPresent() && "admin".equals(roleOpt.get().getRoleCode())) {
                return "admin";
            }
        }
        
        return "user";
    }

    @Operation(summary = "根据ID获取用户详情")
    @GetMapping("/{id}")
    @RequiresPermissions("users:view")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        User user = userOpt.get();
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("phone", user.getPhone());
        result.put("role", user.getRole());
        result.put("status", user.getStatus());
        result.put("createTime", user.getCreateTime());
        
        List<Long> roleIds = userRoleRepository.findRoleIdsByUserId(id);
        result.put("roleIds", roleIds);
        
        return Result.success(result);
    }

    @Operation(summary = "新增用户")
    @PostMapping
    @RequiresPermissions("users:add")
    @Transactional
    public Result<User> create(@RequestBody UserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return Result.error("用户名已存在");
        }
        
        String calculatedRole = calculateRoleField(request.getRoleIds());
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(DigestUtil.md5Hex(request.getPassword() != null ? request.getPassword() : "123456"));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setRole(calculatedRole);
        user.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        
        user = userRepository.save(user);
        
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            for (Long roleId : request.getRoleIds()) {
                var userRole = new com.murder.mysteryshop.entity.UserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                userRoleRepository.save(userRole);
            }
        }
        
        log.info("创建用户: {}, 角色: {}", user.getUsername(), calculatedRole);
        return Result.success("创建成功", user);
    }

    @Operation(summary = "更新用户")
    @PutMapping("/{id}")
    @RequiresPermissions("users:edit")
    public Result<User> update(@PathVariable Long id, @RequestBody UserRequest request) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        User user = userOpt.get();
        
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            Optional<User> existingUser = userRepository.findByUsername(request.getUsername());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                return Result.error("用户名已存在");
            }
            user.setUsername(request.getUsername());
        }
        
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(DigestUtil.md5Hex(request.getPassword()));
        }
        
        if (request.getRealName() != null) {
            user.setRealName(request.getRealName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        
        user = userRepository.save(user);
        
        log.info("更新用户: {}", user.getUsername());
        return Result.success("更新成功", user);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @RequiresPermissions("users:delete")
    @Transactional
    public Result<Void> delete(@PathVariable Long id) {
        if (id == 1) {
            return Result.error("不能删除超级管理员");
        }
        
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        userRoleRepository.deleteByUserId(id);
        userRepository.deleteById(id);
        
        log.info("删除用户: {}", userOpt.get().getUsername());
        return Result.success("删除成功");
    }

    @Operation(summary = "批量删除用户")
    @DeleteMapping("/batch")
    @RequiresPermissions("users:delete")
    @Transactional
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            if (id == 1) {
                return Result.error("不能删除超级管理员");
            }
        }
        
        for (Long id : ids) {
            userRoleRepository.deleteByUserId(id);
            userRepository.deleteById(id);
        }
        
        log.info("批量删除用户: {}", ids);
        return Result.success("批量删除成功");
    }

    @Operation(summary = "分配角色")
    @PostMapping("/{id}/roles")
    @RequiresPermissions("users:role")
    @Transactional
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        userRoleRepository.deleteByUserId(id);
        
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                var userRole = new com.murder.mysteryshop.entity.UserRole();
                userRole.setUserId(id);
                userRole.setRoleId(roleId);
                userRoleRepository.save(userRole);
            }
        }
        
        String calculatedRole = calculateRoleField(roleIds);
        User user = userOpt.get();
        user.setRole(calculatedRole);
        userRepository.save(user);
        
        log.info("为用户 {} 分配角色: {}, 计算的role字段: {}", id, roleIds, calculatedRole);
        return Result.success("分配角色成功");
    }

    @Operation(summary = "重置密码")
    @PostMapping("/{id}/reset-password")
    @RequiresPermissions("users:resetpwd")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody ResetPasswordRequest request) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        String newPassword = request.getNewPassword() != null ? request.getNewPassword() : "123456";
        
        User user = userOpt.get();
        user.setPassword(DigestUtil.md5Hex(newPassword));
        userRepository.save(user);
        
        log.info("重置用户 {} 的密码", user.getUsername());
        return Result.success("重置密码成功");
    }

    @Operation(summary = "更新用户状态")
    @PutMapping("/{id}/status")
    @RequiresPermissions("users:edit")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        if (id == 1) {
            return Result.error("不能禁用超级管理员");
        }
        
        User user = userOpt.get();
        user.setStatus(request.get("status"));
        userRepository.save(user);
        
        log.info("更新用户 {} 的状态", user.getUsername());
        return Result.success("状态更新成功");
    }

    @Operation(summary = "获取所有角色列表")
    @GetMapping("/roles/all")
    public Result<List<Role>> getAllRoles() {
        List<Role> roles = roleRepository.findAllActiveRoles();
        return Result.success(roles);
    }

    @Data
    public static class UserRequest {
        private String username;
        private String password;
        private String realName;
        private String phone;
        private String role;
        private Integer status;
        private List<Long> roleIds;
    }

    @Data
    public static class ResetPasswordRequest {
        private String newPassword;
    }
}
