// ToolMessage.java - 修正后的工具消息类
package com.hes.aichat.dto;

import com.hes.aichat.enums.MessageRole;
import com.hes.aichat.enums.MessageType;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 工具消息类，包含工具调用的结果（MCP功能）
 */
public class ToolMessage extends Message {
    
    @JsonProperty("toolCallId")
    private String toolCallId;
    
    @JsonProperty("toolName")
    private String toolName;
    
    @JsonProperty("content")
    private String content;
    
    @JsonProperty("success")
    private boolean success;
    
    @JsonProperty("error")
    private String error;
    
    // ✅ 无参构造函数（Jackson反序列化必需）
    public ToolMessage() {
        super(MessageRole.TOOL, MessageType.TOOL_RESULT);
    }
    
    // 成功结果的构造函数
    public ToolMessage(String toolCallId, String toolName, String content) {
        super(MessageRole.TOOL, MessageType.TOOL_RESULT);
        this.toolCallId = toolCallId;
        this.toolName = toolName;
        this.content = content;
        this.success = true;
    }
    
    // 错误结果的构造函数
    public ToolMessage(String toolCallId, String toolName, String error, boolean isError) {
        super(MessageRole.TOOL, MessageType.TOOL_RESULT);
        this.toolCallId = toolCallId;
        this.toolName = toolName;
        this.error = error;
        this.success = false;
    }
    
    // ✅ 完整的Getters and Setters（Jackson需要）
    public String getToolCallId() { 
        return toolCallId; 
    }
    
    public void setToolCallId(String toolCallId) { 
        this.toolCallId = toolCallId; 
    }
    
    public String getToolName() { 
        return toolName; 
    }
    
    public void setToolName(String toolName) { 
        this.toolName = toolName; 
    }
    
    public String getContent() { 
        return content; 
    }
    
    public void setContent(String content) { 
        this.content = content; 
    }
    
    public boolean isSuccess() { 
        return success; 
    }
    
    public void setSuccess(boolean success) { 
        this.success = success; 
    }
    
    public String getError() { 
        return error; 
    }
    
    public void setError(String error) { 
        this.error = error; 
    }
    
    @Override
    public String toString() {
        return String.format("ToolMessage{toolCallId='%s', toolName='%s', success=%s, content='%s', error='%s'}", 
                toolCallId, toolName, success, content, error);
    }
}