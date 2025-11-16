package com.hes.aichat.exception;

import com.hes.aichat.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理系统中抛出的各种异常
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * 处理AI服务异常
     */
    @ExceptionHandler(AIServiceException.class)
    public ResponseEntity<ApiResponse<Void>> handleAIServiceException(
            AIServiceException ex, HttpServletRequest request) {
        
        logger.error("AI服务异常: {} - URI: {}", ex.getMessage(), request.getRequestURI());
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(ApiResponse.error("AI服务暂时不可用: " + ex.getMessage(), 503));
    }
    
    /**
     * 处理认证异常
     */
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthException(
            AuthException ex, HttpServletRequest request) {
        
        logger.warn("认证异常: {} - URI: {}", ex.getMessage(), request.getRequestURI());
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ApiResponse.unauthorized(ex.getMessage()));
    }
    
    /**
     * 处理Spring Security认证异常
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentialsException(
            BadCredentialsException ex, HttpServletRequest request) {
        
        logger.warn("认证失败: {} - URI: {}", ex.getMessage(), request.getRequestURI());
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ApiResponse.unauthorized("用户名或密码错误"));
    }
    
    /**
     * 处理访问拒绝异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(
            AccessDeniedException ex, HttpServletRequest request) {
        
        logger.warn("访问被拒绝: {} - URI: {}", ex.getMessage(), request.getRequestURI());
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiResponse.error("权限不足，无法访问该资源", 403));
    }
    
    /**
     * 处理参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        
        BindingResult bindingResult = ex.getBindingResult();
        String errorMessage = bindingResult.getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));
        
        logger.warn("参数验证失败: {} - URI: {}", errorMessage, request.getRequestURI());
        
        return ResponseEntity.badRequest()
            .body(ApiResponse.badRequest("参数验证失败: " + errorMessage));
    }
    
    /**
     * 处理约束违反异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolationException(
            ConstraintViolationException ex, HttpServletRequest request) {
        
        String errorMessage = ex.getConstraintViolations().stream()
            .map(ConstraintViolation::getMessage)
            .collect(Collectors.joining(", "));
        
        logger.warn("约束违反: {} - URI: {}", errorMessage, request.getRequestURI());
        
        return ResponseEntity.badRequest()
            .body(ApiResponse.badRequest("数据验证失败: " + errorMessage));
    }
    
    /**
     * 处理参数类型转换异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatchException(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        
        String errorMessage = String.format("参数 '%s' 的值 '%s' 无法转换为 %s 类型", 
            ex.getName(), ex.getValue(), ex.getRequiredType().getSimpleName());
        
        logger.warn("参数类型转换异常: {} - URI: {}", errorMessage, request.getRequestURI());
        
        return ResponseEntity.badRequest()
            .body(ApiResponse.badRequest(errorMessage));
    }
    
    /**
     * 处理404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoHandlerFoundException(
            NoHandlerFoundException ex, HttpServletRequest request) {
        
        logger.warn("找不到处理器: {} {} - {}", ex.getHttpMethod(), ex.getRequestURL(), ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error("请求的资源不存在", 404));
    }
    
    /**
     * 处理业务异常
     */
    @ExceptionHandler(BussinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(
            BussinessException ex, HttpServletRequest request) {
        
        logger.warn("业务异常: {} - URI: {}", ex.getMessage(), request.getRequestURI());
        
        return ResponseEntity.badRequest()
            .body(ApiResponse.badRequest(ex.getMessage()));
    }
    
    /**
     * 处理资源未找到异常
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(
            ResourceNotFoundException ex, HttpServletRequest request) {
        
        logger.warn("资源未找到: {} - URI: {}", ex.getMessage(), request.getRequestURI());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(ex.getMessage(), 404));
    }
    
    /**
     * 处理所有其他未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(
            Exception ex, HttpServletRequest request) {
        
        logger.error("未处理的异常: {} - URI: {}", ex.getMessage(), request.getRequestURI(), ex);
        
        // 在生产环境中不暴露具体的错误信息
        String message = "服务器内部错误";
        if (logger.isDebugEnabled()) {
            message += ": " + ex.getMessage();
        }
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error(message, 500));
    }
}
