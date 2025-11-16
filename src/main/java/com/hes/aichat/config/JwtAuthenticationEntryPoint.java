package com.hes.aichat.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT认证入口点
 * 处理未认证的请求
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);
    
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                        AuthenticationException authException) throws IOException, ServletException {
        
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        String authHeader = request.getHeader("Authorization");
        
        logger.warn("=== JWT认证失败 ===");
        logger.warn("请求: {} {}", method, requestURI);
        logger.warn("客户端IP: {}", getClientIpAddress(request));
        logger.warn("User-Agent: {}", request.getHeader("User-Agent"));
        logger.warn("Authorization头: {}", authHeader != null ? 
            (authHeader.length() > 30 ? authHeader.substring(0, 30) + "..." : authHeader) : "无");
        logger.warn("认证异常: {} - {}", authException.getClass().getSimpleName(), authException.getMessage());
        
        // 检查请求是否为API请求
        if (requestURI.startsWith("/api/")) {
            handleApiRequest(request, response, authException);
        } else {
        	    logger.error("处理页面请求失败");
            handlePageRequest(request, response, authException);
        }
        
        logger.warn("=== 认证失败处理完成 ===");
    }
    
    /**
     * 处理API请求的认证失败
     */
    /**
     * 处理API请求的认证失败 - 增强版
     */
    private void handleApiRequest(HttpServletRequest request, HttpServletResponse response, 
                                AuthenticationException authException) throws IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("code", 401);
        errorResponse.put("message", getErrorMessage(authException));
        errorResponse.put("timestamp", System.currentTimeMillis());
        errorResponse.put("path", request.getRequestURI());
        
        // 🔍 增强错误详情
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // 检查是否是特定类型的JWT错误
            if (request.getAttribute("jwt.expired") != null) {
                errorResponse.put("error", "token_expired");
                errorResponse.put("details", "JWT Token已过期，请刷新Token或重新登录");
            } else if (request.getAttribute("jwt.invalid") != null) {
                errorResponse.put("error", "token_invalid");
                errorResponse.put("details", "JWT Token格式不正确或签名验证失败");
            } else if (request.getAttribute("jwt.error") != null) {
                errorResponse.put("error", "token_error");
                errorResponse.put("details", "JWT Token处理过程中发生错误");
            } else {
                errorResponse.put("error", "authentication_failed");
                errorResponse.put("details", "Token验证失败，请重新登录");
            }
            
            // 🔍 添加Token长度信息（不暴露实际内容）
            String token = authHeader.substring(7);
            errorResponse.put("tokenLength", token.length());
            errorResponse.put("hasValidFormat", token.split("\\.").length == 3);
            
        } else {
            errorResponse.put("error", "token_missing");
            errorResponse.put("details", "请在请求头中提供有效的JWT Token");
        }
        
        // 🔍 添加请求ID用于日志关联
        String requestId = java.util.UUID.randomUUID().toString().substring(0, 8);
        errorResponse.put("requestId", requestId);
        
        ObjectMapper mapper = new ObjectMapper();
        String jsonResponse = mapper.writeValueAsString(errorResponse);
        
        logger.info("[{}] 返回API认证失败响应: {}", requestId, jsonResponse);
        response.getWriter().write(jsonResponse);
    }
    
    /**
     * 处理页面请求的认证失败
     */
    private void handlePageRequest(HttpServletRequest request, HttpServletResponse response, 
                                 AuthenticationException authException) throws IOException {
        
        String requestURI = request.getRequestURI();
        
        // 保存原始请求URL，登录成功后可以重定向回来
        String redirectUrl = "/login";
        if (!requestURI.equals("/") && !requestURI.equals("/login")) {
            redirectUrl = "/login?redirect=" + java.net.URLEncoder.encode(requestURI, "UTF-8");
        }
        
        logger.info("重定向页面请求到登录页: {} -> {}", requestURI, redirectUrl);
//        response.sendRedirect(redirectUrl);
    }
    
    /**
     * 获取友好的错误消息
     */
    private String getErrorMessage(AuthenticationException authException) {
        String exceptionType = authException.getClass().getSimpleName();
        
        switch (exceptionType) {
            case "BadCredentialsException":
                return "用户名或密码错误";
            case "DisabledException":
                return "账户已被禁用";
            case "AccountExpiredException":
                return "账户已过期";
            case "CredentialsExpiredException":
                return "凭证已过期";
            case "InsufficientAuthenticationException":
                return "认证信息不足，请先登录";
            default:
                return "认证失败，请重新登录";
        }
    }
    
    /**
     * 获取客户端真实IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIP = request.getHeader("X-Real-IP");
        if (xRealIP != null && !xRealIP.isEmpty() && !"unknown".equalsIgnoreCase(xRealIP)) {
            return xRealIP;
        }
        
        return request.getRemoteAddr();
    }
}