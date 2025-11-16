package com.hes.aichat.entity;

import com.hes.aichat.enums.AIProvider;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 聊天会话实体类 - MyBatis版本
 */
public class ChatSession {
    
    private String id;
    private String title;
    private String userId;     // 外键，关联users表
    private AIProvider aiProvider;
    private String model;
    private String systemPrompt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isActive = true;
    
    // 关联对象（用于连表查询）
    private User user;
    private List<ChatMessage> messages;
    
    // 无参构造函数
    public ChatSession() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public ChatSession(String title, String userId, AIProvider aiProvider) {
        this();  // 调用无参构造函数生成ID和时间
        this.title = title;
        this.userId = userId;
        this.aiProvider = aiProvider;
    }
    
    /**
     * 带ID的构造函数 - 用于指定特定ID的情况
     */
    public ChatSession(String id, String title, String userId, AIProvider aiProvider) {
        this.id = id;
        this.title = title;
        this.userId = userId;
        this.aiProvider = aiProvider;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // 完整的Getters and Setters
    public String getId() { return id; }
    
    public void setId(String id) { 
        // 如果传入的ID为null或空，则生成新的UUID
        this.id = (id == null || id.trim().isEmpty()) ? UUID.randomUUID().toString() : id;
    }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public AIProvider getAiProvider() { return aiProvider; }
    public void setAiProvider(AIProvider aiProvider) { this.aiProvider = aiProvider; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public String getSystemPrompt() { return systemPrompt; }
    public void setSystemPrompt(String systemPrompt) { this.systemPrompt = systemPrompt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public User getUser() { return user; }
    
    // 深度拷贝 setUser 方法
    public void setUser(User user) {
        if (user != null) {
            // 使用拷贝构造函数创建一个全新的User对象
            // 这样，外部对原始user的修改不会影响this.user
            this.user = new User(user);
            this.userId = user.getId();
        } else {
            this.user = null;
        }
    }
    
    public List<ChatMessage> getMessages() { return messages; }
    public void setMessages(List<ChatMessage> messages) { this.messages = messages; }
    
    /**
     * 更新时间戳
     */
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 检查ID是否有效
     */
    public boolean hasValidId() {
        return id != null && !id.trim().isEmpty();
    }
    
    @Override
    public String toString() {
        return String.format("ChatSession{id='%s', title='%s', userId='%s', aiProvider=%s}", 
                id, title, userId, aiProvider);
    }
}