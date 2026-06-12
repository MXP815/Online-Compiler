package com.onlinecompiler.controller;

import com.onlinecompiler.dto.request.LoginRequest;
import com.onlinecompiler.dto.request.RegisterRequest;
import com.onlinecompiler.dto.response.ApiResponse;
import com.onlinecompiler.dto.response.AuthResponse;
import com.onlinecompiler.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * 用户注册
     * 
     * @param request 注册请求
     * @return 认证响应
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "注册成功"));
    }
    
    /**
     * 用户登录
     * 
     * @param request 登录请求
     * @return 认证响应
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, "登录成功"));
    }
    
    /**
     * 获取当前用户信息
     * 
     * @return 用户信息
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<com.onlinecompiler.entity.User>> getCurrentUser() {
        com.onlinecompiler.entity.User user = authService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(user, "获取用户信息成功"));
    }
}