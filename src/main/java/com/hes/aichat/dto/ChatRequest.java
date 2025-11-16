package com.hes.aichat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hes.aichat.enums.AIProvider;
import java.util.List;

/**
 * 聊天请求DTO
 */
public class ChatRequest {
    
    @JsonProperty("messages")
    private List<Message> messages;
    
    @JsonProperty("sessionId")
    private String sessionId;
    
    @JsonProperty("userId")
    private String userId;
    
    @JsonProperty("provider")
    private AIProvider provider;
    
    @JsonProperty("model")
    private String model;
    
    @JsonProperty("stream")
    private boolean stream = false;
    
    @JsonProperty("systemPrompt")
    private String systemPrompt;
    
    @JsonProperty("maxTokens")
    private Integer maxTokens;
    
    @JsonProperty("temperature")
    private Double temperature;
    
    // 无参构造函数（Jackson需要）
    public ChatRequest() {}
    
    public ChatRequest(List<Message> messages) {
        this.messages = messages;
    }
    
    public ChatRequest(List<Message> messages, String sessionId, String userId) {
        this.messages = messages;
        this.sessionId = sessionId;
        this.userId = userId;
    }
    
    // 验证请求
    public boolean isValid() {
        return messages != null && !messages.isEmpty() && 
               messages.stream().anyMatch(msg -> msg instanceof UserMessage);
    }
    
    // Getters and Setters
    public List<Message> getMessages() { 
        return messages; 
    }
    
    public void setMessages(List<Message> messages) { 
        this.messages = messages; 
    }
    
    public String getSessionId() { 
        return sessionId; 
    }
    
    public void setSessionId(String sessionId) { 
        this.sessionId = sessionId; 
    }
    
    public String getUserId() { 
        return userId; 
    }
    
    public void setUserId(String userId) { 
        this.userId = userId; 
    }
    
    public AIProvider getProvider() { 
        return provider; 
    }
    
    public void setProvider(AIProvider provider) { 
        this.provider = provider; 
    }
    
    public String getModel() { 
        return model; 
    }
    
    public void setModel(String model) { 
        this.model = model; 
    }
    
    public boolean isStream() { 
        return stream; 
    }
    
    public void setStream(boolean stream) { 
        this.stream = stream; 
    }
    
    public String getSystemPrompt() { 
        return systemPrompt; 
    }
    
    public void setSystemPrompt(String systemPrompt) { 
        this.systemPrompt = systemPrompt; 
    }
    
    public Integer getMaxTokens() { 
        return maxTokens; 
    }
    
    public void setMaxTokens(Integer maxTokens) { 
        this.maxTokens = maxTokens; 
    }
    
    public Double getTemperature() { 
        return temperature; 
    }
    
    public void setTemperature(Double temperature) { 
        this.temperature = temperature; 
    }
    
    @Override
    public String toString() {
        return String.format(
            "ChatRequest{messagesCount=%d, sessionId='%s', userId='%s', provider=%s, model='%s'}", 
            messages != null ? messages.size() : 0, sessionId, userId, provider, model
        );
    }
}