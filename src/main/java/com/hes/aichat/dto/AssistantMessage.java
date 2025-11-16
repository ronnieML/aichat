// AssistantMessage.java - 修正后的AI助手消息类
package com.hes.aichat.dto;

import com.hes.aichat.enums.MessageRole;
import com.hes.aichat.enums.MessageType;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * AI助手消息类，包含模型的回复
 */
public class AssistantMessage extends Message {
    
    @JsonProperty("content")
    private String content;
    
    @JsonProperty("model")
    private String model;
    
    @JsonProperty("finishReason")
    private String finishReason;
    
    @JsonProperty("tokenUsage")
    private TokenUsage tokenUsage;
    
    // ✅ 无参构造函数（Jackson反序列化必需）
    public AssistantMessage() {
        super(MessageRole.ASSISTANT, MessageType.TEXT);
    }
    
    // 带内容参数的构造函数
    public AssistantMessage(String content) {
        super(MessageRole.ASSISTANT, MessageType.TEXT);
        this.content = content;
    }
    
    // 带内容和模型的构造函数
    public AssistantMessage(String content, String model) {
        super(MessageRole.ASSISTANT, MessageType.TEXT);
        this.content = content;
        this.model = model;
    }
    
    // ✅ 完整的Getters and Setters（Jackson需要）
    public String getContent() { 
        return content; 
    }
    
    public void setContent(String content) { 
        this.content = content; 
    }
    
    public String getModel() { 
        return model; 
    }
    
    public void setModel(String model) { 
        this.model = model; 
    }
    
    public String getFinishReason() { 
        return finishReason; 
    }
    
    public void setFinishReason(String finishReason) { 
        this.finishReason = finishReason; 
    }
    
    public TokenUsage getTokenUsage() { 
        return tokenUsage; 
    }
    
    public void setTokenUsage(TokenUsage tokenUsage) { 
        this.tokenUsage = tokenUsage; 
    }
    
    @Override
    public String toString() {
        return String.format("AssistantMessage{content='%s', model='%s', finishReason='%s', tokenUsage=%s}", 
                content, model, finishReason, tokenUsage);
    }
    
    // Token使用情况内部类
    public static class TokenUsage {
        @JsonProperty("promptTokens")
        private int promptTokens;
        
        @JsonProperty("completionTokens")
        private int completionTokens;
        
        @JsonProperty("totalTokens")
        private int totalTokens;
        
        // ✅ 无参构造函数（Jackson反序列化必需）
        public TokenUsage() {}
        
        // 带参数的构造函数
        public TokenUsage(int promptTokens, int completionTokens, int totalTokens) {
            this.promptTokens = promptTokens;
            this.completionTokens = completionTokens;
            this.totalTokens = totalTokens;
        }
        
        // ✅ 完整的Getters and Setters（Jackson需要）
        public int getPromptTokens() { 
            return promptTokens; 
        }
        
        public void setPromptTokens(int promptTokens) { 
            this.promptTokens = promptTokens; 
        }
        
        public int getCompletionTokens() { 
            return completionTokens; 
        }
        
        public void setCompletionTokens(int completionTokens) { 
            this.completionTokens = completionTokens; 
        }
        
        public int getTotalTokens() { 
            return totalTokens; 
        }
        
        public void setTotalTokens(int totalTokens) { 
            this.totalTokens = totalTokens; 
        }
        
        @Override
        public String toString() {
            return String.format("TokenUsage{prompt=%d, completion=%d, total=%d}", 
                    promptTokens, completionTokens, totalTokens);
        }
    }
}