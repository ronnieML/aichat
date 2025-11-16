package com.hes.aichat.service;

import com.hes.aichat.dto.Message;
import com.hes.aichat.dto.ChatResponse;
import com.hes.aichat.enums.AIProvider;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * AI服务统一接口
 * 支持多种AI模型的统一调用
 */
public interface AIService {
    
    /**
     * 获取AI提供商类型
     */
    AIProvider getProvider();
    
    /**
     * 单轮对话
     * @param messages 消息列表（包含system、user、assistant、tool消息）
     * @return 聊天响应
     */
    Mono<ChatResponse> chat(List<Message> messages);
    
    /**
     * 流式对话（服务端推送）
     * @param messages 消息列表
     * @return 流式响应
     */
    Mono<String> chatStream(List<Message> messages);
    
    /**
     * 检查服务可用性
     * @return 是否可用
     */
    Mono<Boolean> isAvailable();
    
    /**
     * 获取支持的模型列表
     * @return 模型名称列表
     */
    List<String> getSupportedModels();
    
    /**
     * 设置当前使用的模型
     * @param model 模型名称
     */
    void setModel(String model);
    
    /**
     * 获取当前模型
     * @return 当前模型名称
     */
    String getCurrentModel();
}