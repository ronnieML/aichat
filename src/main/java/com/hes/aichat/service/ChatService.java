package com.hes.aichat.service;

import com.hes.aichat.dto.*;
import com.hes.aichat.dto.ChatResponse;
import com.hes.aichat.entity.ChatMessage;
import com.hes.aichat.entity.ChatSession;
import com.hes.aichat.entity.User;
import com.hes.aichat.enums.AIProvider;
import com.hes.aichat.enums.MessageRole;
import com.hes.aichat.mapper.ChatMessageMapper;
import com.hes.aichat.mapper.ChatSessionMapper;
import com.hes.aichat.mapper.UserMapper;
import com.hes.aichat.service.AIService;
import com.hes.aichat.service.AIServiceFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;



/**
 * 聊天业务服务
 * 处理聊天逻辑、会话管理、消息存储等
 */
@Service
@Transactional
public class ChatService {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);
    
    @Autowired
    private AIServiceFactory aiServiceFactory;
    
    @Autowired
    private ChatSessionMapper chatSessionMapper;
    
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * 处理聊天请求
     */
    public ChatResponse processChatSync(ChatRequest request) {
        System.out.println("Line 62 ProcessChat - 完全同步版本");
        
        try {
            // 🔍 验证SecurityContext
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null) {
                System.out.println("✅ 在Service层成功获取到SecurityContext: " + authentication.getName());
            } else {
                System.out.println("⚠️ 在Service层SecurityContext为空");
            }
            
            // 1. 验证请求
            if (!request.isValid()) {
                System.out.println("❌ 无效的聊天请求");
                return ChatResponse.error("无效的聊天请求");
            }

            // 2. 获取或创建会话
            ChatSession session = getOrCreateSession(request);

            // 3. 构建完整的消息历史
            List<Message> fullMessages = buildFullMessageHistory(session, request);

            // 4. 获取AI服务
            AIProvider provider = request.getProvider() != null ?
                request.getProvider() : AIProvider.GEMINI;
            AIService aiService = aiServiceFactory.getService(provider);

            // 5. 设置模型（如果指定）
            if (request.getModel() != null) {
                aiService.setModel(request.getModel());
            }
            System.out.println("✅ 模型（如果指定）设置成功");
            
            // 6. 保存用户消息
            saveUserMessages(session, request.getMessages());
            System.out.println("✅ 用户消息保存成功");
            
            // 7. 🔑 完全同步调用AI服务
            ChatResponse response;
            try {
                // 使用block()获取结果，完全移除响应式操作
                response = aiService.chat(fullMessages).block();
                
            } catch (Exception aiException) {
                logger.error("AI服务调用失败", aiException);
                return ChatResponse.error("AI服务调用失败: " + aiException.getMessage());
            }
            
            // 8. 🔑 直接处理响应，不使用.map()
            if (response != null && response.isSuccess()) {
                try {
                    // 保存AI回复
                    saveAssistantMessage(session, response.getMessage());
                    System.out.println("✅ 保存AI回复成功");

                    // 更新会话
                    updateSessionTitle(session, request.getMessages());
                    System.out.println("✅ 更新会话成功");
                    
                    // 设置会话ID
                    response.setSessionId(session.getId());
                    System.out.println("✅ 设置会话ID成功");
                    
                } catch (Exception saveException) {
                    logger.error("保存数据失败", saveException);
                    // 即使保存失败也返回AI响应
                }
            } else {
                return ChatResponse.error("AI服务返回无效响应");
            }
            
            return response;
            
        } catch (Exception e) {
            logger.error("处理聊天请求失败", e);
            // 🔑 直接返回ChatResponse，不返回Mono
            return ChatResponse.error("处理聊天请求失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取或创建聊天会话
     */
    private ChatSession getOrCreateSession(ChatRequest request) {
        if (request.getSessionId() != null) {
            Optional<ChatSession> existingSession = chatSessionMapper.findById(request.getSessionId());
            if (existingSession.isPresent()) {
                return existingSession.get();
            }
        }
        
        // 创建新会话
        User user = null;
        if (request.getUserId() != null) {
            user = userMapper.findById(request.getUserId()).orElse(null);
        }
        logger.info("user id " + user.getId().toString());
        ChatSession session = new ChatSession();
        session.setId(UUID.randomUUID().toString());
        session.setUser(user);
        session.setTitle("新对话");
        session.setAiProvider(request.getProvider() != null ? request.getProvider() : AIProvider.GEMINI);
        session.setModel(request.getModel());
        session.setSystemPrompt(request.getSystemPrompt());
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        session.setActive(true);
        
        logger.info("session user information " + session.getUser().toString());
        
        // This is the fix: replace save() with insertSession()
        chatSessionMapper.insertSession(session);
        return session;
    }
    
    /**
     * 构建完整的消息历史
     */
    private List<Message> buildFullMessageHistory(ChatSession session, ChatRequest request) {
        List<Message> allMessages = new ArrayList<>();
        
        // 1. 添加系统消息
        if (session.getSystemPrompt() != null || request.getSystemPrompt() != null) {
            String systemPrompt = request.getSystemPrompt() != null ? 
                request.getSystemPrompt() : session.getSystemPrompt();
            allMessages.add(new SystemMessage(systemPrompt));
        }
        
        // 2. 添加历史消息（最近20条）
        List<ChatMessage> historyMessages = chatMessageMapper.findBySessionId(session.getId());
        for (ChatMessage msg : historyMessages.subList(Math.max(0, historyMessages.size() - 20), historyMessages.size())) {
            Message message = convertToMessage(msg);
            if (message != null) {
                allMessages.add(message);
            }
        }
        
        // 3. 添加当前请求的消息
        allMessages.addAll(request.getMessages());
        
        return allMessages;
    }
    
    /**
     * 将数据库消息转换为DTO消息
     */
    private Message convertToMessage(ChatMessage chatMessage) {
        try {
            switch (chatMessage.getRole()) {
                case USER:
                    return new UserMessage(chatMessage.getContent());
                case ASSISTANT:
                    AssistantMessage assistantMsg = new AssistantMessage(chatMessage.getContent(), chatMessage.getModel());
                    assistantMsg.setFinishReason(chatMessage.getFinishReason());
                    if (chatMessage.getTotalTokens() != null) {
                        assistantMsg.setTokenUsage(new AssistantMessage.TokenUsage(
                            chatMessage.getPromptTokens(),
                            chatMessage.getCompletionTokens(),
                            chatMessage.getTotalTokens()
                        ));
                    }
                    return assistantMsg;
                case SYSTEM:
                    return new SystemMessage(chatMessage.getContent());
                case TOOL:
                    return new ToolMessage(); // TODO: 实现工具消息转换
                default:
                    return null;
            }
        } catch (Exception e) {
            logger.warn("转换消息失败: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 保存用户消息
     */
    private void saveUserMessages(ChatSession session, List<Message> messages) {
        for (Message message : messages) {
            if (message instanceof UserMessage) {
                UserMessage userMsg = (UserMessage) message;
                ChatMessage chatMessage = new ChatMessage(session.getId(), MessageRole.USER, userMsg.getContent());
                try {
                    chatMessage.setRawData(objectMapper.writeValueAsString(userMsg));
                } catch (Exception e) {
                    logger.warn("序列化用户消息失败", e);
                }
                chatMessageMapper.insertMessage(chatMessage);
            }
        }
    }
    
    /**
     * 保存AI回复消息
     */
    private void saveAssistantMessage(ChatSession session, AssistantMessage assistantMessage) {
        ChatMessage chatMessage = new ChatMessage(session.getId(), MessageRole.ASSISTANT, assistantMessage.getContent());
        chatMessage.setModel(assistantMessage.getModel());
        chatMessage.setFinishReason(assistantMessage.getFinishReason());
        
        if (assistantMessage.getTokenUsage() != null) {
            chatMessage.setPromptTokens(assistantMessage.getTokenUsage().getPromptTokens());
            chatMessage.setCompletionTokens(assistantMessage.getTokenUsage().getCompletionTokens());
            chatMessage.setTotalTokens(assistantMessage.getTokenUsage().getTotalTokens());
        }
        
        try {
            chatMessage.setRawData(objectMapper.writeValueAsString(assistantMessage));
        } catch (Exception e) {
            logger.warn("序列化AI消息失败", e);
        }
        
        chatMessageMapper.insertMessage(chatMessage);
    }
    
    /**
     * 更新会话标题
     */
    private void updateSessionTitle(ChatSession session, List<Message> messages) {
        if ("新对话".equals(session.getTitle()) && !messages.isEmpty()) {
            Message firstUserMessage = messages.stream()
                .filter(msg -> msg instanceof UserMessage)
                .findFirst()
                .orElse(null);
            
            if (firstUserMessage instanceof UserMessage) {
                String content = ((UserMessage) firstUserMessage).getContent();
                String title = content.length() > 50 ? content.substring(0, 50) + "..." : content;
                session.setTitle(title);
                chatSessionMapper.insertSession(session);
            }
        }
    }
    
    /**
     * 获取用户的聊天会话列表
     */
    public List<ChatSession> getUserSessions(String userId, int page, int size) {
        // 1. 在查询前启动分页，页码从1开始，如果需要从0开始请自行+1
        PageHelper.startPage(page, size);
        
        // 2. 调用Mapper方法。Mapper方法现在只返回 List，不再需要 PageRequest 参数
        //    PageHelper 会自动拦截查询并添加分页限制
        List<ChatSession> sessions = chatSessionMapper.findByUserId(userId);
        
        // 3. 直接返回结果列表
        return sessions;
    }
    
    /**
     * 获取会话的消息历史
     */
    public List<ChatMessage> getSessionMessages(String sessionId, int page, int size) {
        // 1. Set pagination parameters using PageHelper.
        // The page number in PageHelper is 1-based. If your code uses 0-based, you might need to use `page + 1`.
        PageHelper.startPage(page, size);

        // 2. Call the MyBatis mapper method.
        // The mapper method should have the signature: List<ChatMessage> findBySessionId(String sessionId)
        // Note: It should not take a PageRequest parameter.
        List<ChatMessage> messages = chatMessageMapper.findBySessionId(sessionId);

        // 3. Return the paginated list directly.
        return messages;
    }
    
    /**
     * 删除会话
     */
    public void deleteSession(String sessionId) {
        chatSessionMapper.softDeleteSession(sessionId);
        chatMessageMapper.softDeleteAllMessagesBySessionId(sessionId);
    }
    
    /**
     * 搜索消息
     */
    public List<ChatMessage> searchMessages(String sessionId, String keyword) {
        return chatMessageMapper.searchMessagesByKeyword(sessionId, keyword);
    }
}