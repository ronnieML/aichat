package com.hes.aichat.exception;

/**
 * 认证异常
 * 当用户认证失败时抛出
 */
public class AuthException extends RuntimeException {
    
    private final String errorCode;
    
    public AuthException(String message) {
        super(message);
        this.errorCode = null;
    }
    
    public AuthException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
    }
    
    public AuthException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public AuthException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("AuthException");
        if (errorCode != null) {
            sb.append("[").append(errorCode).append("]");
        }
        sb.append(": ").append(getMessage());
        return sb.toString();
    }
}