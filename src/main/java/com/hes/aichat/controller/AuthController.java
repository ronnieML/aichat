package com.hes.aichat.controller;

import com.hes.aichat.dto.ApiResponse;
import com.hes.aichat.dto.AuthRequest;
import com.hes.aichat.dto.AuthResponse;
import com.hes.aichat.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 处理用户登录、注册、Token刷新等
 */
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户注册
     * POST /api/v1/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody AuthRequest request) {
        try {
            AuthResponse response = userService.register(request);
            
            if (response.isSuccess()) {
                return ResponseEntity.ok(ApiResponse.success(response));
            } else {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(response.getMessage()));
            }
            
        } catch (Exception e) {
            logger.error("用户注册失败", e);
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("注册失败"));
        }
    }
    
    /**
     * 用户登录
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody AuthRequest request) {
        try {
            logger.info("用户登录请求: {}", request.getUsername());
            
            AuthResponse response = userService.login(request);

            if (response.isSuccess()) {
                logger.info("用户登录成功: {}", request.getUsername());
                return ResponseEntity.ok(ApiResponse.success(response));
            } else {
                logger.warn("登录失败: {}", response.getMessage());
                return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(response.getMessage()));
            }

        } catch (Exception e) {
            logger.error("用户登录失败", e);
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("登录失败"));
        }
    }
 
    
    /**
     * 刷新Token
     * POST /api/v1/auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @RequestHeader("Authorization") String refreshToken) {
        System.out.println("refresh line 89 class AuthContoller");
        try {
            // 移除 "Bearer " 前缀
            if (refreshToken.startsWith("Bearer ")) {
                refreshToken = refreshToken.substring(7);
            }
            
            AuthResponse response = userService.refreshToken(refreshToken);
            
            if (response.isSuccess()) {
                return ResponseEntity.ok(ApiResponse.success(response));
            } else {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(response.getMessage()));
            }
            
        } catch (Exception e) {
            logger.error("刷新Token失败", e);
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("刷新Token失败"));
        }
    }
    
    /**
     * 登出（客户端删除Token即可）
     * POST /api/v1/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout() {
        return ResponseEntity.ok(
            ApiResponse.success("登出成功", "已成功登出")
        );
    }
    
    /**
     * 检查认证状态
     * GET /api/v1/auth/status
     */
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<String>> checkStatus() {
        return ResponseEntity.ok(
            ApiResponse.success("认证服务正常", "Auth Service is UP")
        );
    }
}