package com.hes.aichat.controller;

import com.hes.aichat.dto.ChatRequest;
import com.hes.aichat.dto.ApiResponse;
import com.hes.aichat.dto.ChatResponse;
import com.hes.aichat.entity.ChatMessage;
import com.hes.aichat.entity.ChatSession;
import com.hes.aichat.service.ChatService;
import com.hes.aichat.config.JwtAuthenticationFilter.UserIdAuthenticationToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 聊天API控制器 - 重构版
 * 提供统一的聊天相关HTTP接口
 */
@RestController
@RequestMapping("/api/v1/chat")
@CrossOrigin(origins = "*")
public class ChatController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
    
    @Autowired
    private ChatService chatService;
    
    /**
     * 聊天接口
     * POST /api/v1/chat
     */
    @PostMapping()
    public ResponseEntity<ApiResponse<ChatResponse>> chat(
            @RequestBody ChatRequest request,
            Authentication authentication) {

        logger.info("📡 收到聊天请求");
       	
        try {
            logger.info("收到聊天请求，认证状态: {}", authentication != null ? "已认证" : "未认证");
            
            // 【关键修复】验证用户认证状态
            if (authentication == null || !authentication.isAuthenticated()) {
                logger.warn("用户未认证，拒绝聊天请求");
                return ResponseEntity.status(401)
                    .body(ApiResponse.unauthorized("用户未登录，请先登录"));
            }
            
            // 【关键修复】正确获取用户ID
            String userId = extractUserId(authentication);
            if (userId == null) {
                logger.error("无法从认证信息中获取用户ID");
                return ResponseEntity.status(401)
                    .body(ApiResponse.unauthorized("认证信息异常，请重新登录"));
            }
            
            logger.info("聊天请求用户ID: {}", userId);
            request.setUserId(userId);
            
            // 🔑 关键修复：直接同步调用，不使用Mono
            ChatResponse response = chatService.processChatSync(request);
            if (response.isSuccess()) {
                logger.info("✅ 聊天请求处理成功");
                return ResponseEntity.ok(ApiResponse.success(response));
            } else {
                logger.warn("❌ 聊天请求处理失败: {}", response.getError());
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error(response.getError()));
            }
                
        } catch (Exception e) {
            logger.error("❌ 聊天请求处理异常", e);
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("请求处理失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取用户的聊天会话列表
     * GET /api/v1/chat/sessions
     */
    @GetMapping("/sessions")
    public ResponseEntity<ApiResponse<List<ChatSession>>> getUserSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401)
                    .body(ApiResponse.unauthorized("用户未登录"));
            }
            
            String userId = extractUserId(authentication);
            if (userId == null) {
                return ResponseEntity.status(401)
                    .body(ApiResponse.unauthorized("认证信息异常"));
            }
            
            List<ChatSession> sessions = chatService.getUserSessions(userId, page, size);
            
            return ResponseEntity.ok(ApiResponse.success(sessions));
            
        } catch (Exception e) {
            logger.error("获取会话列表失败", e);
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("获取会话列表失败"));
        }
    }
    
    /**
     * 获取会话的消息历史
     * GET /api/v1/chat/sessions/{sessionId}/messages
     */
    @GetMapping("/sessions/{sessionId}/messages")
    public ResponseEntity<ApiResponse<List<ChatMessage>>> getSessionMessages(
            @PathVariable String sessionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            Authentication authentication) {
        
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401)
                    .body(ApiResponse.unauthorized("用户未登录"));
            }
            
            List<ChatMessage> messages = chatService.getSessionMessages(sessionId, page, size);
            
            return ResponseEntity.ok(ApiResponse.success(messages));
            
        } catch (Exception e) {
            logger.error("获取消息历史失败", e);
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("获取消息历史失败"));
        }
    }
    
    /**
     * 删除会话
     * DELETE /api/v1/chat/sessions/{sessionId}
     */
    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<Void>> deleteSession(
            @PathVariable String sessionId,
            Authentication authentication) {
        
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401)
                    .body(ApiResponse.unauthorized("用户未登录"));
            }
            
            chatService.deleteSession(sessionId);
            
            return ResponseEntity.ok(ApiResponse.success("会话删除成功", null));
            
        } catch (Exception e) {
            logger.error("删除会话失败", e);
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("删除会话失败"));
        }
    }
    
    /**
     * 搜索消息
     * GET /api/v1/chat/sessions/{sessionId}/search
     */
    @GetMapping("/sessions/{sessionId}/search")
    public ResponseEntity<ApiResponse<List<ChatMessage>>> searchMessages(
            @PathVariable String sessionId,
            @RequestParam String keyword,
            Authentication authentication) {
        
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401)
                    .body(ApiResponse.unauthorized("用户未登录"));
            }
            
            List<ChatMessage> messages = chatService.searchMessages(sessionId, keyword);
            
            return ResponseEntity.ok(ApiResponse.success(messages));
            
        } catch (Exception e) {
            logger.error("搜索消息失败", e);
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("搜索消息失败"));
        }
    }
    
    /**
     * 健康检查接口
     * GET /api/v1/chat/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(
            ApiResponse.success("聊天服务运行正常", "Chat Service is UP")
        );
    }
    
    /**
     * 【核心方法】从Authentication中提取用户ID
     * 兼容自定义UserIdAuthenticationToken和标准Authentication
     */
    private String extractUserId(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        
        // 如果是自定义的UserIdAuthenticationToken
        if (authentication instanceof UserIdAuthenticationToken) {
            UserIdAuthenticationToken userIdAuth = (UserIdAuthenticationToken) authentication;
            logger.debug("使用UserIdAuthenticationToken获取用户ID: {}", userIdAuth.getUserId());
            return userIdAuth.getUserId();
        }
        
        // 标准Authentication，getName()应该返回用户ID
        String name = authentication.getName();
        logger.debug("使用标准Authentication获取用户标识: {}", name);
        
        // 如果name看起来像UUID，直接返回
        if (name != null && name.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) {
            return name;
        }
        
        // 否则可能是用户名，需要通过用户名查找用户ID（备用方案）
        // 这里可以添加通过用户名查找用户ID的逻辑
        logger.warn("无法确定用户ID，认证名称: {}", name);
        return name; // 临时返回，后续可能需要改进
    }
}