package com.hes.aichat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 认证请求DTO
 */
public class AuthRequest {
    
    @JsonProperty("username")
    private String username;
    
    @JsonProperty("password")
    private String password;
    
    @JsonProperty("email")
    private String email;
    
    @JsonProperty("nickname")
    private String nickname;
    
    @JsonProperty("rememberMe")
    private boolean rememberMe = false;
    
    @JsonProperty("action")
    private String action; // "login" or "register"
    
    // 无参构造函数（Jackson需要）
    public AuthRequest() {}
    
    public AuthRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    public AuthRequest(String username, String password, String email, String nickname) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.nickname = nickname;
    }
    
    // 验证登录请求
    public boolean isValidLoginRequest() {
        return username != null && !username.trim().isEmpty() &&
               password != null && !password.trim().isEmpty();
    }
    
    // 验证注册请求
    public boolean isValidRegisterRequest() {
        return isValidLoginRequest() && 
               email != null && !email.trim().isEmpty();
    }
    
    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    
    public boolean isRememberMe() { return rememberMe; }
    public void setRememberMe(boolean rememberMe) { this.rememberMe = rememberMe; }
    
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    
    @Override
    public String toString() {
        return String.format("AuthRequest{username='%s', email='%s', action='%s', rememberMe=%s}", 
                username, email, action, rememberMe);
    }
}