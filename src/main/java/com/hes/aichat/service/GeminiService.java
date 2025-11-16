// GeminiService.java - 重构后的Gemini服务实现
package com.hes.aichat.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hes.aichat.controller.DebugController;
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
 * Google Gemini AI服务实现
 * 
 * 这个服务类负责：
 * 1. 与Google Gemini API进行交互
 * 2. 处理对话消息的格式转换
 * 3. 管理HTTP客户端和代理配置
 * 4. 提供同步和流式聊天功能
 * 5. 解析API响应并返回统一格式
 * 
 * 实现了AIService接口，提供标准化的AI服务接口
 */
@Service
public class GeminiService implements AIService {

    private final DebugController debugController;
    
    // 日志记录器，用于记录服务运行过程中的信息和错误
    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);
    
    // === 配置属性注入 ===
    // 从application.yml或application.properties中注入的配置值
    
    /**
     * Gemini API密钥
     * 必须在配置文件中设置 gemini.api.key
     */
    @Value("${gemini.api.key}")
    private String apiKey;
    
    /**
     * 当前使用的Gemini模型
     * 默认值为 gemini-1.5-flash，可通过 gemini.model 配置覆盖
     */
    @Value("${gemini.model:gemini-1.5-flash}")
    private String currentModel;
    
    /**
     * 是否启用代理
     * 默认为false，可通过 gemini.proxy.enabled 配置
     */
    @Value("${gemini.proxy.enabled:true}")
    private boolean proxyEnabled;
    
    /**
     * 代理服务器主机地址
     * 默认为localhost，可通过 gemini.proxy.host 配置
     */
    @Value("${gemini.proxy.host:127.0.0.1}")
    private String proxyHost;
    
    /**
     * 代理服务器端口
     * 默认为10808，可通过 gemini.proxy.port 配置
     */
    @Value("${gemini.proxy.port:10808}")
    private int proxyPort;
    
    // === 核心组件 ===
    
    /**
     * Jackson JSON对象映射器
     * 用于解析API响应的JSON数据
     */
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Spring WebFlux响应式HTTP客户端
     * 用于发送HTTP请求到Gemini API
     */
    private final WebClient webClient;
    
    /**
     * 构造函数
     * 在服务初始化时创建WebClient实例
     */
    public GeminiService(DebugController debugController) {
        this.webClient = createWebClient();
        this.debugController = debugController;
    }
    
    /**
     * 创建配置好的WebClient实例
     * 
     * 配置包括：
     * - 基础URL设置
     * - 超时时间配置
     * - 代理设置（如果启用）
     * - 默认请求头
     * 
     * @return 配置完成的WebClient实例
     */
    private WebClient createWebClient() {
        // 创建HttpClient并设置30秒响应超时
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(30));
        System.out.println("line 116 GeminiService");
        // 如果启用了代理，配置HTTP代理
        if (proxyEnabled) {
            httpClient = httpClient.proxy(proxy -> proxy
                    .type(ProxyProvider.Proxy.HTTP)  // 使用HTTP代理类型
                    .host(proxyHost)                 // 设置代理主机
                    .port(proxyPort));               // 设置代理端口
        }
        
        // 构建WebClient实例
        return WebClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1")  // Gemini API的基础URL
                .defaultHeader("Content-Type", "application/json")        // 设置默认Content-Type
                .clientConnector(new ReactorClientHttpConnector(httpClient)) // 使用配置的HttpClient
                .build();
    }
    
    /**
     * 获取AI服务提供商标识
     * 
     * @return AIProvider.GEMINI 表示这是Gemini服务
     */
    @Override
    public AIProvider getProvider() {
        return AIProvider.GEMINI;
    }
    
    /**
     * 发送聊天请求并获取响应
     * 
     * 这是主要的对话接口，处理流程：
     * 1. 将消息列表转换为Gemini API格式
     * 2. 发送POST请求到generateContent端点
     * 3. 解析响应并返回ChatResponse对象
     * 4. 处理可能的错误情况
     * 
     * @param messages 对话消息列表，包含用户消息、助手消息、系统消息等
     * @return Mono<ChatResponse> 响应式包装的聊天响应对象
//     */
//    @Override
//    public Mono<ChatResponse> chat(List<Message> messages) {
//    	for (int i = 0; i < messages.size(); i++) {
//    		System.out.println("Message      " + String.valueOf(i) + "    " + messages.get(i));
//    	}
//        return webClient.post()
//                .uri("/models/gemini-1.5-flash:generateContent")
//                .header("Authorization", "Bearer " + apiKey)
//                .bodyValue(buildRequest(messages))
//                .retrieve()
//                .bodyToMono(String.class)
//                .map(this::parseResponse)
//                .onErrorResume(throwable -> Mono.just(ChatResponse.error("Gemini API调用失败: " + throwable.getMessage())));
//    }
    
    
//    @Override
//    public Mono<ChatResponse> chat(List<Message> messages) {
//        for (int i = 0; i < messages.size(); i++) {
//            System.out.println("消息 " + String.valueOf(i) + " " + messages.get(i));
//        }
//        
//        HttpClient httpClient = HttpClient.create()
//                .responseTimeout(Duration.ofSeconds(30));
//        httpClient = httpClient.proxy(proxy -> proxy
//                .type(ProxyProvider.Proxy.HTTP)  // 使用HTTP代理类型
//                .host(proxyHost)                 // 设置代理主机
//                .port(proxyPort));               // 设置代理端口
//
//        WebClient webClient = WebClient.builder()
//            .baseUrl("https://generativelanguage.googleapis.com/v1")  // Gemini API的基础URL
//            .defaultHeader("Content-Type", "application/json")        // 设置默认Content-Type
//            .clientConnector(new ReactorClientHttpConnector(httpClient)) // 使用配置的HttpClient
//            .build();
//        return webClient.post()
//                .uri("/models/gemini-1.5-flash:generateContent?key="+apiKey)
////                .header("Authorization", "Bearer " + apiKey)
//                .bodyValue(buildRequest(messages))
//                .retrieve()
//                .bodyToMono(String.class)
//                .map(this::parseResponse)
//                .doOnNext(result -> {
//                    // 打印最终结果
//                	logger.debug("=== 聊天函数执行结果 ===");
//                	logger.debug("执行成功: " + result.isSuccess());
//                	logger.debug("时间戳: " + result.getTimestamp());
//                	logger.debug("会话ID: " + result.getSessionId());
//                	logger.debug("消息ID: " + result.getMessageId());
//                    
//                    if (result.isSuccess() && result.getMessage() != null) {
//                        logger.debug("AI回复内容: " + result.getMessage().getContent());
//                        logger.debug("使用模型: " + result.getMessage().getModel());
//                        logger.debug("完成原因: " + result.getMessage().getFinishReason());
//                        if (result.getMessage().getTokenUsage() != null) {
//                        	logger.debug("Token使用情况 - 提示词: " + result.getMessage().getTokenUsage().getPromptTokens() 
//                                    + ", 回复: " + result.getMessage().getTokenUsage().getCompletionTokens()
//                                    + ", 总计: " + result.getMessage().getTokenUsage().getTotalTokens());
//                        }
//                    } else {
//                    	logger.debug("错误信息: " + result.getError());
//                    }
//                    logger.debug("=== 结果输出完毕 ===");
//                })
////                .onErrorResume(throwable -> {
////                	logger.error("=== 聊天函数执行异常 ===");
////                	logger.error("异常类型: " + throwable.getClass().getSimpleName());
////                	logger.error("异常信息: " + throwable.getMessage());
////                	logger.error("=== 异常输出完毕 ===");
////                    
////                    return Mono.just(ChatResponse.error("Gemini API调用失败: " + throwable.getMessage()));
////    })
//               ;
//    }
////    

    @Override
    public Mono<ChatResponse> chat(List<Message> messages) {
        logger.debug("=== 开始处理聊天请求 ===");
        
        // 打印消息信息
        for (int i = 0; i < messages.size(); i++) {
            logger.debug("消息 " + i + ": " + messages.get(i));
        }
        HttpClient httpClient = HttpClient.create()
              .responseTimeout(Duration.ofSeconds(30));
      httpClient = httpClient.proxy(proxy -> proxy
              .type(ProxyProvider.Proxy.HTTP)  // 使用HTTP代理类型
              .host(proxyHost)                 // 设置代理主机
              .port(proxyPort));               // 设置代理端口

      WebClient webClient = WebClient.builder()
          .baseUrl("https://generativelanguage.googleapis.com/v1")  // Gemini API的基础URL
          .defaultHeader("Content-Type", "application/json")        // 设置默认Content-Type
          .clientConnector(new ReactorClientHttpConnector(httpClient)) // 使用配置的HttpClient
          .build();
        try {
            // 构建请求体
            Map<String, Object> requestBody = buildRequest(messages);
            logger.debug("请求体构建完成");
            
            return webClient.post()
                    .uri("/models/gemini-1.5-flash:generateContent?key=" + apiKey)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnNext(response -> {
                        logger.debug("=== 收到API响应 ===");
                        logger.debug("响应长度: " + (response != null ? response.length() : 0));
                        if (response != null && response.length() > 500) {
                            logger.debug("响应内容(截取前500字符): " + response.substring(0, 500) + "...");
                        } else {
                            logger.debug("完整响应内容: " + response);
                        }
                    })
                    .map(response -> {
                        try {
                            logger.debug("=== 开始解析响应 ===");
                            ChatResponse result = parseResponse(response);
                            logger.debug("响应解析完成，成功状态: " + result.isSuccess());
                            return result;
                        } catch (Exception e) {
                            logger.error("解析响应时发生异常", e);
                            return ChatResponse.error("解析响应失败: " + e.getMessage());
                        }
                    })
                    .doOnNext(result -> {
                        logger.debug("=== 聊天函数执行结果 ===");
                        logger.debug("执行成功: " + result.isSuccess());
                        logger.debug("时间戳: " + result.getTimestamp());
                        logger.debug("会话ID: " + result.getSessionId());
                        logger.debug("消息ID: " + result.getMessageId());
                        
                        if (result.isSuccess() && result.getMessage() != null) {
                            logger.debug("AI回复内容: " + result.getMessage().getContent());
                            logger.debug("使用模型: " + result.getMessage().getModel());
                            logger.debug("完成原因: " + result.getMessage().getFinishReason());
                            if (result.getMessage().getTokenUsage() != null) {
                                logger.debug("Token使用情况 - 提示词: " + result.getMessage().getTokenUsage().getPromptTokens() 
                                            + ", 回复: " + result.getMessage().getTokenUsage().getCompletionTokens()
                                            + ", 总计: " + result.getMessage().getTokenUsage().getTotalTokens());
                            }
                        } else {
                            logger.debug("错误信息: " + result.getError());
                        }
                        logger.debug("=== 结果输出完毕 ===");
                    })
                    .onErrorResume(throwable -> {
                        logger.error("=== 聊天函数执行异常 ===");
                        logger.error("异常类型: " + throwable.getClass().getSimpleName());
                        logger.error("异常信息: " + throwable.getMessage());
                        if (throwable.getCause() != null) {
                            logger.error("异常原因: " + throwable.getCause().getMessage());
                        }
                        logger.error("异常堆栈: ", throwable);
                        logger.error("=== 异常输出完毕 ===");
                        
                        // 根据异常类型返回不同的错误信息
                        String errorMessage = "Gemini API调用失败";
                        if (throwable instanceof java.net.ConnectException) {
                            errorMessage = "网络连接失败，请检查代理设置";
                        } else if (throwable instanceof java.util.concurrent.TimeoutException) {
                            errorMessage = "请求超时，请稍后重试";
                        } else if (throwable.getMessage() != null && throwable.getMessage().contains("401")) {
                            errorMessage = "API密钥认证失败，请检查配置";
                        } else if (throwable.getMessage() != null && throwable.getMessage().contains("429")) {
                            errorMessage = "API调用频率超限，请稍后重试";
                        } else if (throwable.getMessage() != null) {
                            errorMessage = errorMessage + ": " + throwable.getMessage();
                        }
                        
                        return Mono.just(ChatResponse.error(errorMessage));
                    })
                    .doFinally(signalType -> {
                        logger.debug("=== 聊天请求处理完成，信号类型: " + signalType + " ===");
                    });
                    
        } catch (Exception e) {
            logger.error("构建请求时发生异常", e);
            return Mono.just(ChatResponse.error("构建请求失败: " + e.getMessage()));
        }
    }
    
    


    
    
    /**
     * 发送流式聊天请求
     * 
     * 用于实时对话场景，可以逐步接收响应内容
     * 注意：这里简化了流式处理，实际应用中可能需要更复杂的流处理逻辑
     * 
     * @param messages 对话消息列表
     * @return Mono<String> 响应式包装的文本响应
     */
    @Override
    public Mono<String> chatStream(List<Message> messages) {
        // Gemini流式响应实现
        return webClient.post()
                .uri("/models/{model}:streamGenerateContent", currentModel) // 使用流式端点
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(buildRequest(messages))
                .retrieve()
                .bodyToMono(String.class)
                .map(this::extractTextFromResponse);  // 提取响应中的文本内容
    }
    
    /**
     * 检查Gemini服务是否可用
     * 
     * 通过调用模型列表API来测试连接性和认证状态
     * 
     * @return Mono<Boolean> 如果服务可用返回true，否则返回false
     */
    @Override
    public Mono<Boolean> isAvailable() {
        return webClient.get()
                .uri("/models")                                      // 访问模型列表端点
                .header("Authorization", "Bearer " + apiKey)
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> true)                               // 如果成功获取响应，返回true
                .onErrorReturn(false);                               // 如果出现错误，返回false
    }
    
    /**
     * 获取支持的模型列表
     * 
     * @return 支持的Gemini模型名称列表
     */
    @Override
    public List<String> getSupportedModels() {
        return Arrays.asList(
                "gemini-1.5-flash",    // 快速响应模型，适合日常对话
                "gemini-1.5-pro",      // 专业版模型，功能更强大
                "gemini-1.0-pro"       // 1.0版本的专业模型
        );
    }
    
    /**
     * 设置当前使用的模型
     * 
     * @param model 要设置的模型名称
     * @throws IllegalArgumentException 如果模型不在支持列表中
     */
    @Override
    public void setModel(String model) {
        if (getSupportedModels().contains(model)) {
            this.currentModel = model;
        } else {
            throw new IllegalArgumentException("不支持的Gemini模型: " + model);
        }
    }
    
    /**
     * 获取当前使用的模型名称
     * 
     * @return 当前模型名称
     */
    @Override
    public String getCurrentModel() {
        return currentModel;
    }
    
    /**
     * 构建Gemini API请求体
     * 
     * 将通用的Message对象列表转换为Gemini API期望的JSON格式
     * 
     * Gemini API的消息格式特点：
     * - 系统消息通过systemInstruction字段单独设置
     * - 用户消息role为"user"
     * - 助手消息role为"model"（不是"assistant"）
     * - 工具消息role为"function"
     * - 每个消息包含parts数组，每个part包含text字段
     * 
     * @param messages 通用消息列表
     * @return 符合Gemini API格式的请求体Map
     */
    private Map<String, Object> buildRequest(List<Message> messages) {
        Map<String, Object> request = new HashMap<>();
        List<Map<String, Object>> contents = new ArrayList<>();
        
        // 遍历所有消息，转换为Gemini格式
        for (Message message : messages) {
            Map<String, Object> content = new HashMap<>();
            List<Map<String, Object>> parts = new ArrayList<>();
            
            if (message instanceof SystemMessage) {
                // Gemini的系统消息通过systemInstruction字段设置，不加入contents数组
                SystemMessage systemMsg = (SystemMessage) message;
                request.put("systemInstruction", Map.of(
                        "role", "user",  // 系统指令的role固定为user
                        "parts", List.of(Map.of("text", systemMsg.getContent()))
                ));
                continue;  // 系统消息处理完毕，跳过后续处理
            } else if (message instanceof UserMessage) {
                // 用户消息
                UserMessage userMsg = (UserMessage) message;
                content.put("role", "user");
                parts.add(Map.of("text", userMsg.getContent()));
            } else if (message instanceof AssistantMessage) {
                // 助手消息，注意Gemini使用"model"而不是"assistant"
                AssistantMessage assistantMsg = (AssistantMessage) message;
                content.put("role", "model");
                parts.add(Map.of("text", assistantMsg.getContent()));
            } else if (message instanceof ToolMessage) {
                // 工具/函数调用消息
                ToolMessage toolMsg = (ToolMessage) message;
                content.put("role", "function");
                parts.add(Map.of("text", toolMsg.getContent()));
            }
            
            // 将parts添加到content中，再将content添加到contents数组
            content.put("parts", parts);
            contents.add(content);
        }
        
        // 将所有对话内容添加到请求中
        request.put("contents", contents);
        
        // 设置生成配置参数
        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.7);      // 控制输出的随机性，0.7是平衡值
        generationConfig.put("maxOutputTokens", 2048); // 最大输出token数量
        generationConfig.put("topP", 0.8);             // 核采样参数，控制词汇选择范围
        generationConfig.put("topK", 40);              // Top-K采样，选择前40个最可能的词汇
        request.put("generationConfig", generationConfig);
        
        return request;
    }
    
    /**
     * 解析Gemini API响应
     * 
     * Gemini API响应的JSON结构：
     * {
     *   "candidates": [
     *     {
     *       "content": {
     *         "parts": [{"text": "实际回复内容"}]
     *       },
     *       "finishReason": "STOP"
     *     }
     *   ],
     *   "usageMetadata": {
     *     "promptTokenCount": 10,
     *     "candidatesTokenCount": 20,
     *     "totalTokenCount": 30
     *   }
     * }
     * 
     * @param jsonResponse API返回的JSON字符串
     * @return ChatResponse对象，包含解析后的消息和元数据
     */
    private ChatResponse parseResponse(String jsonResponse) {
        try {
            // 使用Jackson解析JSON
            JsonNode root = objectMapper.readTree(jsonResponse);
            
            // 提取回复文本内容
            // 路径：candidates[0].content.parts[0].text
            String text = root
                    .path("candidates")      // 获取候选回复数组
                    .get(0)                  // 取第一个候选回复
                    .path("content")         // 获取内容对象
                    .path("parts")           // 获取parts数组
                    .get(0)                  // 取第一个part
                    .path("text")            // 获取文本字段
                    .asText();               // 转换为字符串
            
            // 提取完成原因（STOP, MAX_TOKENS等）
            String finishReason = root
                    .path("candidates")
                    .get(0)
                    .path("finishReason")
                    .asText();
            
            // 获取token使用情况统计
            JsonNode usageMetadata = root.path("usageMetadata");
            int promptTokens = usageMetadata.path("promptTokenCount").asInt(0);     // 输入token数
            int responseTokens = usageMetadata.path("candidatesTokenCount").asInt(0); // 输出token数
            int totalTokens = usageMetadata.path("totalTokenCount").asInt(0);       // 总token数
            
            // 创建AssistantMessage对象
            AssistantMessage assistantMessage = new AssistantMessage(text.trim(), currentModel);
            assistantMessage.setFinishReason(finishReason);
            assistantMessage.setTokenUsage(new AssistantMessage.TokenUsage(
                    promptTokens, responseTokens, totalTokens));
            
            // 返回成功的ChatResponse
            return ChatResponse.success(assistantMessage);
            
        } catch (Exception e) {
            // 解析失败时记录错误日志并返回错误响应
            logger.error("解析Gemini响应失败", e);
            return ChatResponse.error("解析响应失败: " + e.getMessage());
        }
    }
    
    /**
     * 从响应中提取文本内容（兼容原有方法）
     * 
     * 这是一个简化版本的响应解析方法，主要用于流式响应或简单的文本提取
     * 
     * @param jsonResponse JSON响应字符串
     * @return 清理后的文本内容
     */
    public String extractTextFromResponse(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            
            // 提取文本内容（路径同parseResponse方法）
            String text = root
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
            
            
            logger.info("response json " + text);
            // 清理文本：去除首尾空格，将多个连续换行符替换为单个换行符
            return text.trim().replaceAll("\\n\\n+", "\n");
            
        } catch (Exception e) {
            logger.error("解析Gemini API响应失败: " + e.getMessage());
            return "解析响应失败，请重试。";
        }
    }
}