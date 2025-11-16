package com.hes.aichat.exception;

/**
 * 业务异常
 * 当业务逻辑处理出现错误时抛出
 */
public class BussinessException extends RuntimeException {
    
    private final String errorCode;
    
    public BussinessException(String message) {
        super(message);
        this.errorCode = null;
    }
    
    public BussinessException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
    }
    
    public BussinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public BussinessException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}