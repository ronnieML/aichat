package com.hes.aichat.exception;

/**
 * AI服务异常
 * 当AI服务调用失败或不可用时抛出
 */
public class AIServiceException extends RuntimeException {
    
    private final String provider;
    private final String errorCode;
    
    public AIServiceException(String message) {
        super(message);
        this.provider = null;
        this.errorCode = null;
    }
    
    public AIServiceException(String message, Throwable cause) {
        super(message, cause);
        this.provider = null;
        this.errorCode = null;
    }
    
    public AIServiceException(String provider, String message) {
        super(message);
        this.provider = provider;
        this.errorCode = null;
    }
    
    public AIServiceException(String provider, String errorCode, String message) {
        super(message);
        this.provider = provider;
        this.errorCode = errorCode;
    }
    
    public AIServiceException(String provider, String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.provider = provider;
        this.errorCode = errorCode;
    }
    
    public String getProvider() {
        return provider;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("AIServiceException");
        if (provider != null) {
            sb.append("[").append(provider).append("]");
        }
        if (errorCode != null) {
            sb.append("[").append(errorCode).append("]");
        }
        sb.append(": ").append(getMessage());
        return sb.toString();
    }
}