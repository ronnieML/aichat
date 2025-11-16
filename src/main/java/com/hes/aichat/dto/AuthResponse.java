package com.hes.aichat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 认证响应DTO
 */
public class AuthResponse {
    
    @JsonProperty("success")
    private boolean success;
    
    @JsonProperty("token")
    private String token;
    
    @JsonProperty("refreshToken")
    private String refreshToken;
    
    @JsonProperty("expiresIn")
    private long expiresIn;
    
    @JsonProperty("user")
    private UserInfo user;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("timestamp")
    private long timestamp;
    
    // 无参构造函数（Jackson需要）
    public AuthResponse() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public AuthResponse(boolean success, String token, String refreshToken, 
                       long expiresIn, UserInfo user, String message) {
        this.success = success;
        this.token = token;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.user = user;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }
    
    // 静态工厂方法 - 成功响应
    public static AuthResponse success(String token, String refreshToken, 
                                     long expiresIn, UserInfo user) {
        return new AuthResponse(true, token, refreshToken, expiresIn, user, "登录成功");
    }
    
    // 静态工厂方法 - 失败响应
    public static AuthResponse error(String message) {
        return new AuthResponse(false, null, null, 0, null, message);
    }
    
    // 用户信息内部类
    public static class UserInfo {
        @JsonProperty("id")
        private String id;
        
        @JsonProperty("username")
        private String username;
        
        @JsonProperty("email")
        private String email;
        
        @JsonProperty("nickname")
        private String nickname;
        
        @JsonProperty("avatar")
        private String avatar;
        
        @JsonProperty("role")
        private String role;
        
        // 无参构造函数（Jackson需要）
        public UserInfo() {}
        
        public UserInfo(String id, String username, String email, String nickname) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.nickname = nickname;
        }
        
        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }
        
        public String getAvatar() { return avatar; }
        public void setAvatar(String avatar) { this.avatar = avatar; }
        
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        
        @Override
        public String toString() {
            return String.format("UserInfo{id='%s', username='%s', email='%s', nickname='%s'}", 
                    id, username, email, nickname);
        }
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    
    public long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(long expiresIn) { this.expiresIn = expiresIn; }
    
    public UserInfo getUser() { return user; }
    public void setUser(UserInfo user) { this.user = user; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    
    @Override
    public String toString() {
        return String.format("AuthResponse{success=%s, message='%s', user=%s}", 
                success, message, user);
    }
    
    
}
