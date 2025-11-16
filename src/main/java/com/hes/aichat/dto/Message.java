package com.hes.aichat.dto;

import com.hes.aichat.enums.MessageRole;
import com.hes.aichat.enums.MessageType;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

// 消息基类，所有具体消息类的父类
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "role")
@JsonSubTypes({
    @JsonSubTypes.Type(value = SystemMessage.class, name = "SYSTEM"),
    @JsonSubTypes.Type(value = UserMessage.class, name = "USER"),
    @JsonSubTypes.Type(value = AssistantMessage.class, name = "ASSISTANT"),
    @JsonSubTypes.Type(value = ToolMessage.class, name = "TOOL")
})
public abstract class Message {

    // 消息角色
    @JsonProperty("role")
    private MessageRole role;

    // 消息类型
    @JsonProperty("type")
    private MessageType type;

    // 消息时间戳
    @JsonProperty("timestamp")
    private long timestamp;

    // ✅ 添加无参构造函数（Jackson反序列化必需）
    public Message() {
        this.timestamp = System.currentTimeMillis();
    }

    // 带参数的构造函数，由子类调用
    public Message(MessageRole role, MessageType type) {
        this.role = role;
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters（Jackson需要这些）
    public MessageRole getRole() { 
        return role; 
    }
    
    public void setRole(MessageRole role) { 
        this.role = role; 
    }

    public MessageType getType() { 
        return type; 
    }
    
    public void setType(MessageType type) { 
        this.type = type; 
    }

    public long getTimestamp() { 
        return timestamp; 
    }
    
    public void setTimestamp(long timestamp) { 
        this.timestamp = timestamp; 
    }
}