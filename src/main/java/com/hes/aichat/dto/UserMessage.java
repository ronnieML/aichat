// UserMessage.java - 修正后的用户消息类
package com.hes.aichat.dto;

import com.hes.aichat.enums.MessageRole;
import com.hes.aichat.enums.MessageType;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * 用户消息类，包含用户的实际问题或指令
 */
public class UserMessage extends Message {
    
    @JsonProperty("content")
    private String content;
    
    @JsonProperty("userId")
    private String userId;
    
    @JsonProperty("attachments")
    private List<String> attachments;
    
    // ✅ 无参构造函数（Jackson反序列化必需）
    public UserMessage() {
        super(MessageRole.USER, MessageType.TEXT);
    }
    
    // 带内容参数的构造函数
    public UserMessage(String content) {
        super(MessageRole.USER, MessageType.TEXT);
        this.content = content;
    }
    
    // 带内容和用户ID的构造函数
    public UserMessage(String content, String userId) {
        super(MessageRole.USER, MessageType.TEXT);
        this.content = content;
        this.userId = userId;
    }
    
    // ✅ 完整的Getters and Setters（Jackson需要）
    public String getContent() { 
        return content; 
    }
    
    public void setContent(String content) { 
        this.content = content; 
    }
    
    public String getUserId() { 
        return userId; 
    }
    
    public void setUserId(String userId) { 
        this.userId = userId; 
    }
    
    public List<String> getAttachments() { 
        return attachments; 
    }
    
    public void setAttachments(List<String> attachments) { 
        this.attachments = attachments; 
    }
    
    @Override
    public String toString() {
        return String.format("UserMessage{content='%s', userId='%s', attachments=%s}", 
                content, userId, attachments);
    }
}
