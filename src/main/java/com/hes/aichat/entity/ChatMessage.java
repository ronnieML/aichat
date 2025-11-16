package com.hes.aichat.entity;

import com.hes.aichat.enums.MessageRole;
import com.hes.aichat.enums.MessageType;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 聊天消息实体类 - MyBatis版本
 * 纯POJO类，不使用JPA注解
 */
public class ChatMessage {
    
    private String id;
    private String sessionId;  // 外键，关联chat_sessions表
    private MessageRole role;
    private MessageType type;
    private String content;
    private String rawData;    // 存储原始消息数据（JSON格式）
    private Integer tokenCount;
    private LocalDateTime createdAt;
    private boolean isDeleted = false;
    
    // AI响应相关字段
    private String model;
    private String finishReason;
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer totalTokens;
    
    // 关联对象（用于连表查询）
    private ChatSession session;
    
    
    // 无参构造函数
    public ChatMessage() {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.createdAt = LocalDateTime.now();
        this.isDeleted = false;
    }

    // 带参构造函数 - 基础版本
    public ChatMessage(String sessionId, MessageRole role, String content) {
        this(); // 调用无参构造函数，初始化基础字段
        this.sessionId = sessionId;
        this.role = role;
        this.content = content;
        this.type = MessageType.TEXT; // 默认文本类型
        this.tokenCount = 0; // 初始化为0，后续计算
    }

    // 带参构造函数 - 完整版本
    public ChatMessage(String sessionId, MessageRole role, MessageType type, String content) {
        this(); // 调用无参构造函数，初始化基础字段
        this.sessionId = sessionId;
        this.role = role;
        this.type = type;
        this.content = content;
        this.tokenCount = 0; // 初始化为0，后续计算
    }

    // 带参构造函数 - AI响应专用
    public ChatMessage(String sessionId, MessageRole role, MessageType type, String content, 
                      String model, Integer promptTokens, Integer completionTokens) {
        this(sessionId, role, type, content); // 调用上面的构造函数
        this.model = model;
        this.promptTokens = promptTokens;
        this.completionTokens = completionTokens;
        this.totalTokens = (promptTokens != null && completionTokens != null) ? 
                          promptTokens + completionTokens : null;
    }
    
    // 完整的Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    
    public MessageRole getRole() { return role; }
    public void setRole(MessageRole role) { this.role = role; }
    
    public MessageType getType() { return type; }
    public void setType(MessageType type) { this.type = type; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getRawData() { return rawData; }
    public void setRawData(String rawData) { this.rawData = rawData; }
    
    public Integer getTokenCount() { return tokenCount; }
    public void setTokenCount(Integer tokenCount) { this.tokenCount = tokenCount; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public String getFinishReason() { return finishReason; }
    public void setFinishReason(String finishReason) { this.finishReason = finishReason; }
    
    public Integer getPromptTokens() { return promptTokens; }
    public void setPromptTokens(Integer promptTokens) { this.promptTokens = promptTokens; }
    
    public Integer getCompletionTokens() { return completionTokens; }
    public void setCompletionTokens(Integer completionTokens) { this.completionTokens = completionTokens; }
    
    public Integer getTotalTokens() { return totalTokens; }
    public void setTotalTokens(Integer totalTokens) { this.totalTokens = totalTokens; }
    
    public ChatSession getSession() { return session; }
    public void setSession(ChatSession session) { this.session = session; }
    
    @Override
    public String toString() {
        return String.format("ChatMessage{id='%s', sessionId='%s', role=%s, type=%s, content='%s'}", 
                id, sessionId, role, type, content != null ? content.substring(0, Math.min(50, content.length())) + "..." : null);
    }
}