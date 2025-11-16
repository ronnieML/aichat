package com.hes.aichat.service;

import com.hes.aichat.enums.AIProvider;
import com.hes.aichat.service.AIService;
import com.hes.aichat.service.GeminiService;
import com.hes.aichat.service.GLMService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * AI服务工厂类 - 支持多种AI提供商
 * 根据配置创建对应的AI服务实例
 */
@Component
public class AIServiceFactory {
    
    private final Map<AIProvider, AIService> services = new HashMap<>();
    
    @Value("${ai.default.provider:gemini}")
    private String defaultProvider;
    
    @Autowired(required = false)
    private GeminiService geminiService;
    
    @Autowired(required = false)
    private GLMService glmService;
    
    // 如果有其他AI服务，在这里注入
    // @Autowired(required = false)
    // private OpenAIService openAIService;
    
    // @Autowired(required = false)
    // private ClaudeService claudeService;
    
    /**
     * 初始化所有可用的AI服务
     */
    @PostConstruct
    public void initializeServices() {
        // 注册Gemini服务
        if (geminiService != null) {
            services.put(AIProvider.GEMINI, geminiService);
            System.out.println("✅ Gemini服务已注册");
        }
        
        // 注册GLM服务
        if (glmService != null) {
            services.put(AIProvider.GLM, glmService);
            System.out.println("✅ GLM服务已注册");
        }
        
        // 注册其他AI服务
        // if (openAIService != null) {
        //     services.put(AIProvider.OPENAI, openAIService);
        //     System.out.println("✅ OpenAI服务已注册");
        // }
        
        // if (claudeService != null) {
        //     services.put(AIProvider.CLAUDE, claudeService);
        //     System.out.println("✅ Claude服务已注册");
        // }
        
        System.out.println(String.format("🚀 AI服务工厂初始化完成，共注册 %d 个服务: %s", 
            services.size(), getAvailableProviders()));
    }
    
    /**
     * 获取指定的AI服务
     * @param provider AI提供商
     * @return AI服务实例
     */
    public AIService getService(AIProvider provider) {
        AIService service = services.get(provider);
        if (service == null) {
            throw new IllegalArgumentException(
                String.format("不支持的AI提供商: %s。可用的提供商: %s", 
                    provider, getAvailableProviders()));
        }
        return service;
    }
    
    /**
     * 获取默认AI服务
     * @return 默认AI服务实例
     */
    public AIService getDefaultService() {
        try {
            AIProvider provider = AIProvider.valueOf(defaultProvider.toUpperCase());
            return getService(provider);
        } catch (IllegalArgumentException e) {
            // 如果默认提供商不可用，使用第一个可用的服务
            if (!services.isEmpty()) {
                AIProvider firstAvailable = services.keySet().iterator().next();
                System.out.println(String.format("⚠️ 默认AI提供商 %s 不可用，使用 %s 作为备选", 
                    defaultProvider, firstAvailable));
                return services.get(firstAvailable);
            }
            throw new RuntimeException("没有可用的AI服务");
        }
    }
    
    /**
     * 获取所有可用的AI服务
     * @return AI服务映射
     */
    public Map<AIProvider, AIService> getAllServices() {
        return new HashMap<>(services);
    }
    
    /**
     * 检查指定提供商是否可用
     * @param provider AI提供商
     * @return 是否可用
     */
    public boolean isProviderAvailable(AIProvider provider) {
        return services.containsKey(provider);
    }
    
    /**
     * 获取可用的提供商列表
     * @return 提供商名称集合
     */
    public Set<AIProvider> getAvailableProviders() {
        return services.keySet();
    }
    
    /**
     * 获取可用提供商的字符串表示
     * @return 逗号分隔的提供商名称
     */
    public String getAvailableProvidersString() {
        return services.keySet().toString();
    }
    
    /**
     * 根据字符串获取AI服务
     * @param providerName 提供商名称（字符串）
     * @return AI服务实例
     */
    public AIService getServiceByName(String providerName) {
        try {
            AIProvider provider = AIProvider.valueOf(providerName.toUpperCase());
            return getService(provider);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                String.format("无效的AI提供商名称: %s。可用的提供商: %s", 
                    providerName, getAvailableProviders()));
        }
    }
    
    /**
     * 智能选择AI服务
     * 根据消息内容和需求自动选择最合适的AI服务
     * @param messageCount 消息数量
     * @param hasImages 是否包含图片
     * @param needsTools 是否需要工具调用
     * @return 推荐的AI服务
     */
    public AIService getRecommendedService(int messageCount, boolean hasImages, boolean needsTools) {
        // 如果需要视觉能力，优先选择支持的模型
        if (hasImages) {
            if (isProviderAvailable(AIProvider.GLM)) {
                GLMService glm = (GLMService) getService(AIProvider.GLM);
                if (glm.getSupportedModels().contains("glm-4v")) {
                    glm.setModel("glm-4v");
                    return glm;
                }
            }
            if (isProviderAvailable(AIProvider.GEMINI)) {
                return getService(AIProvider.GEMINI); // Gemini支持图片
            }
        }
        
        // 如果需要工具调用，选择支持的模型
        if (needsTools) {
            if (isProviderAvailable(AIProvider.GLM)) {
                GLMService glm = (GLMService) getService(AIProvider.GLM);
                glm.setModel("glm-4"); // GLM-4支持function calling
                return glm;
            }
            if (isProviderAvailable(AIProvider.GEMINI)) {
                return getService(AIProvider.GEMINI);
            }
        }
        
        // 对于长对话，选择性价比高的模型
        if (messageCount > 10) {
            if (isProviderAvailable(AIProvider.GLM)) {
                GLMService glm = (GLMService) getService(AIProvider.GLM);
                glm.setModel("glm-3-turbo"); // 更经济的选择
                return glm;
            }
        }
        
        // 默认选择
        return getDefaultService();
    }
    
    /**
     * 获取服务健康状态
     * @return 各服务的健康状态
     */
    public Map<AIProvider, Boolean> getServicesHealthStatus() {
        Map<AIProvider, Boolean> healthStatus = new HashMap<>();
        
        for (Map.Entry<AIProvider, AIService> entry : services.entrySet()) {
            try {
                Boolean isHealthy = entry.getValue().isAvailable().block();
                healthStatus.put(entry.getKey(), isHealthy != null && isHealthy);
            } catch (Exception e) {
                healthStatus.put(entry.getKey(), false);
            }
        }
        
        return healthStatus;
    }
    
    /**
     * 获取服务统计信息
     * @return 服务统计
     */
    public Map<String, Object> getServicesStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalServices", services.size());
        stats.put("availableProviders", getAvailableProviders());
        stats.put("defaultProvider", defaultProvider);
        stats.put("healthStatus", getServicesHealthStatus());
        
        // 统计支持的模型数量
        int totalModels = services.values().stream()
            .mapToInt(service -> service.getSupportedModels().size())
            .sum();
        stats.put("totalSupportedModels", totalModels);
        
        return stats;
    }
}