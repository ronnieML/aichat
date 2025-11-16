package com.hes.aichat.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

/**
 * 调试控制器 - 用于测试认证状态
 */
@RestController
@RequestMapping("/api/debug")
public class DebugController {
    
    private static final Logger logger = LoggerFactory.getLogger(DebugController.class);
    
    /**
     * 检查当前session状态
     */
    @GetMapping("/session")
    public Map<String, Object> checkSession(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        HttpSession session = request.getSession(false);
        
        logger.info("=== Session调试信息 ===");
        logger.info("Session存在: {}", session != null);
        
        result.put("sessionExists", session != null);
        
        if (session != null) {
            result.put("sessionId", session.getId());
            result.put("creationTime", session.getCreationTime());
            result.put("lastAccessedTime", session.getLastAccessedTime());
            result.put("maxInactiveInterval", session.getMaxInactiveInterval());
            result.put("authenticated", session.getAttribute("authenticated"));
            
            // 记录所有session属性
            Map<String, Object> attributes = new HashMap<>();
            java.util.Enumeration<String> names = session.getAttributeNames();
            while (names.hasMoreElements()) {
                String name = names.nextElement();
                Object value = session.getAttribute(name);
                attributes.put(name, value);
                logger.info("Session属性 {} = {}", name, value);
            }
            result.put("attributes", attributes);
        } else {
            logger.info("Session不存在");
        }
        
        return result;
    }
    
    /**
     * 手动设置认证状态（用于测试）
     */
    @GetMapping("/set-auth")
    public Map<String, Object> setAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        session.setAttribute("authenticated", true);
        session.setAttribute("userId", "test-user");
        
        logger.info("手动设置认证状态成功");
        logger.info("Session ID: {}", session.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "认证状态已设置");
        result.put("sessionId", session.getId());
        
        return result;
    }
}