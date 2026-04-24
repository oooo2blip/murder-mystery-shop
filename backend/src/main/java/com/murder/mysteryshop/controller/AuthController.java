package com.murder.mysteryshop.controller;

import cn.hutool.crypto.digest.DigestUtil;
import com.murder.mysteryshop.common.Result;
import com.murder.mysteryshop.entity.User;
import com.murder.mysteryshop.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Tag(name = "认证管理", description = "登录认证相关接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostConstruct
    public void init() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(DigestUtil.md5Hex("123456"));
            admin.setRealName("管理员");
            admin.setRole("admin");
            admin.setStatus(1);
            userRepository.save(admin);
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
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        result.put("token", "mock-token-" + user.getId());
        
        return Result.success("登录成功", result);
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        Optional<User> userOpt = userRepository.findById(1L);
        if (userOpt.isEmpty()) {
            return Result.error("用户不存在");
        }
        
        User user = userOpt.get();
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        
        return Result.success(result);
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
}
