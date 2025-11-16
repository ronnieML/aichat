package com.hes.aichat.enums;

/**
 * 消息类型枚举
 * 定义消息的内容类型
 */
public enum MessageType {
    /**
     * 文本消息
     */
    TEXT("text"),
    
    /**
     * 图片消息
     */
    IMAGE("image"),
    
    /**
     * 工具调用消息
     */
    TOOL_CALL("tool_call"),
    
    /**
     * 工具结果消息
     */
    TOOL_RESULT("tool_result"),
    
    /**
     * 文件消息
     */
    FILE("file"),
    
    /**
     * 音频消息
     */
    AUDIO("audio"),
    
    /**
     * 视频消息
     */
    VIDEO("video");
    
    private final String value;
    
    MessageType(String value) {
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
    public static MessageType fromValue(String value) {
        for (MessageType type : MessageType.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的消息类型: " + value);
    }
    
    /**
     * 检查是否为多媒体类型
     */
    public boolean isMultimedia() {
        return this == IMAGE || this == AUDIO || this == VIDEO || this == FILE;
    }
    
    /**
     * 检查是否为工具相关类型
     */
    public boolean isToolRelated() {
        return this == TOOL_CALL || this == TOOL_RESULT;
    }
}
