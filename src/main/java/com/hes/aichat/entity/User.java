package com.hes.aichat.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户实体类 - MyBatis版本
 */
public class User {
    
    private String id;
    private String username;
    private String email;
    private String password;
    private String nickname;
    private String avatar;
    private UserRole role = UserRole.USER;
    private UserStatus status = UserStatus.ACTIVE;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;
    
    // 关联对象（用于连表查询）
    private List<ChatSession> chatSessions;
    
    // 无参构造函数
    public User() {}
    
    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
 // ⭐ 新增的深度拷贝构造函数
    public User(User other) {
        // 1. 复制所有基本数据类型和不可变对象（如String）
        this.id = other.id;
        this.username = other.username;
        this.email = other.email;
        this.password = other.password;
        this.nickname = other.nickname;
        this.avatar = other.avatar;
        this.role = other.role; // 枚举是特殊的，直接复制即可
        this.status = other.status; // 枚举是特殊的，直接复制即可
        this.createdAt = other.createdAt;
        this.updatedAt = other.updatedAt;
        this.lastLoginAt = other.lastLoginAt;
    }
    
    // 用户角色枚举
    public enum UserRole {
        USER, ADMIN, MODERATOR
    }
    
    // 用户状态枚举
    public enum UserStatus {
        ACTIVE, INACTIVE, BANNED
    }
    
    // 完整的Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    
    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    
    public List<ChatSession> getChatSessions() { return chatSessions; }
    public void setChatSessions(List<ChatSession> chatSessions) { this.chatSessions = chatSessions; }
    
    @Override
    public String toString() {
        return String.format("User{id='%s', username='%s', email='%s', role=%s, status=%s}", 
                id, username, email, role, status);
    }
}