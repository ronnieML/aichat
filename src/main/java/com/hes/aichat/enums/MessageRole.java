package com.hes.aichat.enums;

/**
 * 消息角色枚举
 * 定义消息的发送方角色
 */
public enum MessageRole {
    /**
     * 系统角色 - 用于设置AI的行为和规则
     */
    SYSTEM("system"),
    
    /**
     * 用户角色 - 用户发送的消息
     */
    USER("user"), 
    
    /**
     * 助手角色 - AI助手的回复
     */
    ASSISTANT("assistant"),
    
    /**
     * 工具角色 - 工具调用的结果
     */
    TOOL("tool");
    
    private final String value;
    
    MessageRole(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public String toString() {
        return value;
    }
    
    /**
     * 根据字符串值获取对应的枚举
     */
    public static MessageRole fromValue(String value) {
        for (MessageRole role : MessageRole.values()) {
            if (role.value.equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("未知的消息角色: " + value);
    }
}