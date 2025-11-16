package com.hes.aichat.dto;

import com.hes.aichat.dto.Message;
import com.hes.aichat.enums.MessageRole;
import com.hes.aichat.enums.MessageType;
import com.fasterxml.jackson.annotation.JsonProperty;

// 系统消息类，继承自Message
public class SystemMessage extends Message {

    // 消息内容，可以包含角色或指令
    @JsonProperty("content")
    private String content;

    // 系统角色或人格设定
    @JsonProperty("persona")
    private String persona;

    // 详细指令
    @JsonProperty("instructions")
    private String instructions;

    // ✅ 添加无参构造函数（Jackson反序列化必需）
    public SystemMessage() {
        super(MessageRole.SYSTEM, MessageType.TEXT);
    }

    // 带内容参数的构造函数
    public SystemMessage(String content) {
        super(MessageRole.SYSTEM, MessageType.TEXT);
        this.content = content;
    }

    // 带人格和指令参数的构造函数，会自动构建content
    public SystemMessage(String persona, String instructions) {
        super(MessageRole.SYSTEM, MessageType.TEXT);
        this.persona = persona;
        this.instructions = instructions;
        this.content = buildSystemPrompt(persona, instructions);
    }

    // 根据人格和指令构建系统提示词
    private String buildSystemPrompt(String persona, String instructions) {
        StringBuilder prompt = new StringBuilder();
        if (persona != null && !persona.trim().isEmpty()) {
            prompt.append("你是一个").append(persona).append("。");
        }
        if (instructions != null && !instructions.trim().isEmpty()) {
            prompt.append(instructions);
        }
        return prompt.toString();
    }

    // Getters and Setters（Jackson需要这些来设置属性值）
    public String getContent() { 
        return content; 
    }
    
    public void setContent(String content) { 
        this.content = content; 
    }

    public String getPersona() { 
        return persona; 
    }
    
    public void setPersona(String persona) { 
        this.persona = persona; 
    }

    public String getInstructions() { 
        return instructions; 
    }
    
    public void setInstructions(String instructions) { 
        this.instructions = instructions; 
    }

    @Override
    public String toString() {
        return String.format("SystemMessage{content='%s', persona='%s', instructions='%s'}", 
                content, persona, instructions);
    }
}