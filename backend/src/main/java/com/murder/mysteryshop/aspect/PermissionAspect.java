package com.murder.mysteryshop.aspect;

import com.murder.mysteryshop.annotation.Logical;
import com.murder.mysteryshop.annotation.RequiresPermissions;
import com.murder.mysteryshop.exception.BusinessException;
import com.murder.mysteryshop.repository.MenuRepository;
import com.murder.mysteryshop.repository.RoleMenuRepository;
import com.murder.mysteryshop.repository.UserRoleRepository;
import com.murder.mysteryshop.security.UserDetailsImpl;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Aspect
@Component
public class PermissionAspect {

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private RoleMenuRepository roleMenuRepository;

    @Autowired
    private MenuRepository menuRepository;

    @Around("@annotation(com.murder.mysteryshop.annotation.RequiresPermissions)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        
        RequiresPermissions requiresPermissions = method.getAnnotation(RequiresPermissions.class);
        if (requiresPermissions == null) {
            return point.proceed();
        }
        
        String[] requiredPermissions = requiresPermissions.value();
        Logical logical = requiresPermissions.logical();
        
        if (requiredPermissions.length == 0) {
            return point.proceed();
        }
        
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Long userId = userDetails.getUserId();
        
        List<String> userPermissions = getUserPermissions(userId);
        
        boolean hasPermission;
        if (logical == Logical.AND) {
            hasPermission = userPermissions.containsAll(Arrays.asList(requiredPermissions));
        } else {
            hasPermission = Arrays.stream(requiredPermissions)
                    .anyMatch(userPermissions::contains);
        }
        
        if (!hasPermission) {
            throw new BusinessException(403, "没有权限访问该资源");
        }
        
        return point.proceed();
    }

    private List<String> getUserPermissions(Long userId) {
        List<Long> roleIds = userRoleRepository.findRoleIdsByUserId(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        
        List<Long> menuIds = roleMenuRepository.findMenuIdsByRoleIds(roleIds);
        if (menuIds.isEmpty()) {
            return List.of();
        }
        
        return menuRepository.findByIdsAndStatus(menuIds).stream()
                .filter(menu -> menu.getPermission() != null && !menu.getPermission().isEmpty())
                .map(menu -> menu.getPermission().split(","))
                .flatMap(Arrays::stream)
                .distinct()
                .toList();
    }
}
