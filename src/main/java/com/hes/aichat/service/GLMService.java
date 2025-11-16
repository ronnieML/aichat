package com.hes.aichat.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hes.aichat.dto.*;
import com.hes.aichat.dto.ChatResponse;
import com.hes.aichat.enums.AIProvider;
import com.hes.aichat.enums.MessageRole;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.transport.ProxyProvider;

import java.time.Duration;
import java.util.*;

/**
 * 智谱GLM AI服务实现 - 修复版本
 * 从配置文件读取API密钥和其他配置参数
 */
@Service
public class GLMService implements AIService {
    
    private static final Logger logger = LoggerFactory.getLogger(GLMService.class);
    
    // ==================== 配置参数注入 ====================
    
    @Value("${glm.api.key:}")
    private String apiKey;
    
    @Value("${glm.api.base-url:https://open.bigmodel.cn}")
    private String baseUrl;
    
    @Value("${glm.model:glm-4}")
    private String currentModel;
    
    @Value("${glm.timeout:30}")
    private int timeoutSeconds;
    
    @Value("${glm.temperature:0.7}")
    private double temperature;
    
    @Value("${glm.max-tokens:2048}")
    private int maxTokens;
    
    @Value("${glm.top-p:0.9}")
    private double topP;
    
    @Value("${glm.repetition-penalty:1.1}")
    private double repetitionPenalty;
    
    @Value("${glm.proxy.enabled:false}")
    private boolean proxyEnabled;
    
    @Value("${glm.proxy.host:127.0.0.1}")
    private String proxyHost;
    
    @Value("${glm.proxy.port:10808}")
    private int proxyPort;
    
    // API端点
    private static final String API_ENDPOINT = "/api/paas/v4/chat/completions";
    
    // 支持的模型列表
    private static final List<String> SUPPORTED_MODELS = Arrays.asList(
            "glm-4",           // GLM-4 最新模型
            "glm-4v",          // GLM-4 视觉模型
            "glm-3-turbo",     // GLM-3 Turbo
            "chatglm3-6b",     // ChatGLM3-6B
            "chatglm2-6b",     // ChatGLM2-6B
            "chatglm_lite",    // ChatGLM Lite
            "chatglm_std",     // ChatGLM Standard
            "chatglm_pro"      // ChatGLM Pro
    );
    
    // ==================== 组件初始化 ====================
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    private WebClient webClient;
    
    /**
     * 初始化方法 - 在配置注入后执行
     */
    @jakarta.annotation.PostConstruct
    public void init() {
        // 验证配置
        if (apiKey == null || apiKey.trim().isEmpty()) {
            logger.warn("GLM API密钥未配置，服务将不可用");
        }
        
        this.webClient = createWebClient();
        logger.info("GLMService初始化完成 - 模型: {}, 基础URL: {}, 代理: {}", 
                currentModel, baseUrl, proxyEnabled ? "已启用" : "已禁用");
    }
    
    /**
     * 创建WebClient实例
     */
    private WebClient createWebClient() {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(timeoutSeconds));
        
        // 如果启用代理
        if (proxyEnabled) {
            httpClient = httpClient.proxy(proxy -> proxy
                    .type(ProxyProvider.Proxy.HTTP)
                    .host(proxyHost)
                    .port(proxyPort));
            logger.info("GLM服务启用代理: {}:{}", proxyHost, proxyPort);
        }
        
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Content-Type", "application/json")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
    
    // ==================== AIService接口实现 ====================
    
    @Override
    public AIProvider getProvider() {
        return AIProvider.GLM;
    }
    
    /**
     * 单轮对话
     */
    @Override
    public Mono<ChatResponse> chat(List<Message> messages) {
        // 检查API密钥
        if (!isConfigured()) {
            return Mono.just(ChatResponse.error("GLM服务未配置API密钥"));
        }
        
        logger.debug("GLM开始处理聊天请求，消息数量: {}", messages.size());
        
        return webClient.post()
                .uri(API_ENDPOINT)
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(buildRequest(messages))
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseResponse)
                .doOnSuccess(response -> logger.debug("GLM聊天请求处理完成: {}", response.isSuccess()))
                .onErrorMap(throwable -> {
                    logger.error("GLM API调用失败", throwable);
                    return new RuntimeException("GLM服务暂时不可用: " + throwable.getMessage());
                });
    }
    
    /**
     * 流式对话
     */
    @Override
    public Mono<String> chatStream(List<Message> messages) {
        if (!isConfigured()) {
            return Mono.just("GLM服务未配置API密钥");
        }
        
        logger.debug("GLM开始处理流式聊天请求");
        
        Map<String, Object> request = buildRequest(messages);
        request.put("stream", true);
        
        return webClient.post()
                .uri(API_ENDPOINT)
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::extractTextFromStreamResponse);
    }
    
    /**
     * 检查服务可用性
     */
    @Override
    public Mono<Boolean> isAvailable() {
        if (!isConfigured()) {
            return Mono.just(false);
        }
        
        logger.debug("检查GLM服务可用性");
        
        List<Message> testMessages = List.of(new UserMessage("Hello"));
        
        return webClient.post()
                .uri(API_ENDPOINT)
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(buildRequest(testMessages))
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> {
                    logger.debug("GLM服务可用性检查成功");
                    return true;
                })
                .onErrorReturn(false)
                .timeout(Duration.ofSeconds(10));
    }
    
    @Override
    public List<String> getSupportedModels() {
        return new ArrayList<>(SUPPORTED_MODELS);
    }
    
    @Override
    public void setModel(String model) {
        if (SUPPORTED_MODELS.contains(model)) {
            String oldModel = this.currentModel;
            this.currentModel = model;
            logger.info("GLM模型已切换: {} -> {}", oldModel, model);
        } else {
            throw new IllegalArgumentException("不支持的GLM模型: " + model + 
                ". 支持的模型: " + String.join(", ", SUPPORTED_MODELS));
        }
    }
    
    @Override
    public String getCurrentModel() {
        return currentModel;
    }
    
    // ==================== 私有方法 ====================
    
    /**
     * 检查是否已配置API密钥
     */
    private boolean isConfigured() {
        return apiKey != null && !apiKey.trim().isEmpty() && 
               !apiKey.equals("your-glm-api-key-here");
    }
    
    /**
     * 构建发送给GLM API的请求体
     */
    private Map<String, Object> buildRequest(List<Message> messages) {
        Map<String, Object> request = new HashMap<>();
        
        // 设置模型
        request.put("model", currentModel);
        
        // 转换消息格式
        List<Map<String, Object>> glmMessages = new ArrayList<>();
        
        for (Message message : messages) {
            Map<String, Object> glmMessage = new HashMap<>();
            
            if (message instanceof SystemMessage) {
                SystemMessage systemMsg = (SystemMessage) message;
                glmMessage.put("role", "system");
                glmMessage.put("content", systemMsg.getContent());
                
            } else if (message instanceof UserMessage) {
                UserMessage userMsg = (UserMessage) message;
                glmMessage.put("role", "user");
                glmMessage.put("content", userMsg.getContent());
                
            } else if (message instanceof AssistantMessage) {
                AssistantMessage assistantMsg = (AssistantMessage) message;
                glmMessage.put("role", "assistant");
                glmMessage.put("content", assistantMsg.getContent());
                
            } else if (message instanceof ToolMessage) {
                ToolMessage toolMsg = (ToolMessage) message;
                glmMessage.put("role", "tool");
                glmMessage.put("content", toolMsg.getContent());
                glmMessage.put("tool_call_id", toolMsg.getToolCallId());
            }
            
            if (!glmMessage.isEmpty()) {
                glmMessages.add(glmMessage);
            }
        }
        
        request.put("messages", glmMessages);
        
        // 设置生成参数（从配置文件读取）
        request.put("stream", false);
        request.put("max_tokens", maxTokens);
        request.put("temperature", temperature);
        request.put("top_p", topP);
        
        // GLM特有参数
        request.put("do_sample", true);
        request.put("repetition_penalty", repetitionPenalty);
        
        logger.debug("构建GLM请求: 模型={}, 消息数={}, 参数=temp:{},maxTokens:{}", 
                currentModel, glmMessages.size(), temperature, maxTokens);
        
        return request;
    }
    
    /**
     * 解析GLM API响应
     */
    private ChatResponse parseResponse(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            
            // 检查是否有错误
            if (root.has("error")) {
                JsonNode error = root.get("error");
                String errorMessage = error.get("message").asText();
                String errorCode = error.has("code") ? error.get("code").asText() : "unknown";
                logger.error("GLM API返回错误: {} - {}", errorCode, errorMessage);
                return ChatResponse.error("GLM服务错误: " + errorMessage);
            }
            
            // 解析正常响应
            JsonNode choices = root.get("choices");
            if (choices == null || choices.size() == 0) {
                logger.error("GLM响应格式错误：缺少choices字段");
                return ChatResponse.error("GLM响应格式错误：缺少choices字段");
            }
            
            JsonNode choice = choices.get(0);
            JsonNode messageNode = choice.get("message");
            
            if (messageNode == null) {
                logger.error("GLM响应格式错误：缺少message字段");
                return ChatResponse.error("GLM响应格式错误：缺少message字段");
            }
            
            String content = messageNode.get("content").asText();
            String finishReason = choice.has("finish_reason") ? 
                choice.get("finish_reason").asText() : "stop";
            
            // 获取token使用情况
            JsonNode usage = root.get("usage");
            AssistantMessage.TokenUsage tokenUsage = null;
            if (usage != null) {
                int promptTokens = usage.has("prompt_tokens") ? usage.get("prompt_tokens").asInt() : 0;
                int completionTokens = usage.has("completion_tokens") ? usage.get("completion_tokens").asInt() : 0;
                int totalTokens = usage.has("total_tokens") ? usage.get("total_tokens").asInt() : 0;
                
                tokenUsage = new AssistantMessage.TokenUsage(promptTokens, completionTokens, totalTokens);
                logger.debug("GLM Token使用情况: prompt={}, completion={}, total={}", 
                        promptTokens, completionTokens, totalTokens);
            }
            
            // 创建AssistantMessage
            AssistantMessage assistantMessage = new AssistantMessage(content, currentModel);
            assistantMessage.setFinishReason(finishReason);
            assistantMessage.setTokenUsage(tokenUsage);
            
            logger.debug("GLM响应解析成功，内容长度: {}", content.length());
            return ChatResponse.success(assistantMessage);
            
        } catch (Exception e) {
            logger.error("解析GLM响应失败", e);
            return ChatResponse.error("解析GLM响应失败: " + e.getMessage());
        }
    }
    
    /**
     * 从流式响应中提取文本内容
     */
    private String extractTextFromStreamResponse(String streamResponse) {
        try {
            StringBuilder fullContent = new StringBuilder();
            String[] lines = streamResponse.split("\n");
            
            for (String line : lines) {
                if (line.startsWith("data: ") && !line.equals("data: [DONE]")) {
                    String jsonData = line.substring(6);
                    JsonNode chunk = objectMapper.readTree(jsonData);
                    
                    JsonNode choices = chunk.get("choices");
                    if (choices != null && choices.size() > 0) {
                        JsonNode delta = choices.get(0).get("delta");
                        if (delta != null && delta.has("content")) {
                            fullContent.append(delta.get("content").asText());
                        }
                    }
                }
            }
            
            return fullContent.toString();
            
        } catch (Exception e) {
            logger.error("解析GLM流式响应失败", e);
            return "解析流式响应失败，请重试。";
        }
    }
    
    /**
     * 兼容方法：提取文本内容
     */
    public String extractTextFromResponse(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            
            JsonNode choices = root.get("choices");
            if (choices != null && choices.size() > 0) {
                JsonNode message = choices.get(0).get("message");
                if (message != null && message.has("content")) {
                    String text = message.get("content").asText();
                    return text.trim().replaceAll("\\n\\n+", "\n");
                }
            }
            
            return "无法从GLM响应中提取内容";
            
        } catch (Exception e) {
            logger.error("提取GLM文本内容失败: " + e.getMessage());
            return "提取内容失败，请重试。";
        }
    }
    
    /**
     * 获取当前配置信息（调试用）
     */
    public Map<String, Object> getCurrentConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("baseUrl", baseUrl);
        config.put("currentModel", currentModel);
        config.put("timeout", timeoutSeconds);
        config.put("temperature", temperature);
        config.put("maxTokens", maxTokens);
        config.put("topP", topP);
        config.put("proxyEnabled", proxyEnabled);
        config.put("apiKeyConfigured", isConfigured());
        config.put("supportedModels", SUPPORTED_MODELS);
        return config;
    }
}