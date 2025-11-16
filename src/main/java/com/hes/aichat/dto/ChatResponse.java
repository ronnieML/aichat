package com.hes.aichat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 聊天响应DTO
 */
public class ChatResponse {
    
    @JsonProperty("success")
    private boolean success;
    
    @JsonProperty("message")
    private AssistantMessage message;
    
    @JsonProperty("error")
    private String error;
    
    @JsonProperty("sessionId")
    private String sessionId;
    
    @JsonProperty("messageId")
    private String messageId;
    
    @JsonProperty("timestamp")
    private long timestamp;
    
    // 无参构造函数（Jackson需要）
    public ChatResponse() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public ChatResponse(boolean success, AssistantMessage message, String error) {
        this.success = success;
        this.message = message;
        this.error = error;
        this.timestamp = System.currentTimeMillis();
    }
    
    // 静态工厂方法 - 成功响应
    public static ChatResponse success(AssistantMessage message) {
        return new ChatResponse(true, message, null);
    }
    
    public static ChatResponse success(AssistantMessage message, String sessionId) {
        ChatResponse response = new ChatResponse(true, message, null);
        response.setSessionId(sessionId);
        return response;
    }
    
    public static ChatResponse success(AssistantMessage message, String sessionId, String messageId) {
        ChatResponse response = new ChatResponse(true, message, null);
        response.setSessionId(sessionId);
        response.setMessageId(messageId);
        return response;
    }
    
    // 静态工厂方法 - 失败响应
    public static ChatResponse error(String error) {
        return new ChatResponse(false, null, error);
    }
    
    // Getters and Setters
    public boolean isSuccess() { 
        return success; 
    }
    
    public void setSuccess(boolean success) { 
        this.success = success; 
    }
    
    public AssistantMessage getMessage() { 
        return message; 
    }
    
    public void setMessage(AssistantMessage message) { 
        this.message = message; 
    }
    
    public String getError() { 
        return error; 
    }
    
    public void setError(String error) { 
        this.error = error; 
    }
    
    public String getSessionId() { 
        return sessionId; 
    }
    
    public void setSessionId(String sessionId) { 
        this.sessionId = sessionId; 
    }
    
    public String getMessageId() { 
        return messageId; 
    }
    
    public void setMessageId(String messageId) { 
        this.messageId = messageId; 
    }
    
    public long getTimestamp() { 
        return timestamp; 
    }
    
    public void setTimestamp(long timestamp) { 
        this.timestamp = timestamp; 
    }
    
    @Override
    public String toString() {
        return String.format("ChatResponse{success=%s, sessionId='%s', messageId='%s', error='%s'}", 
                success, sessionId, messageId, error);
    }
}