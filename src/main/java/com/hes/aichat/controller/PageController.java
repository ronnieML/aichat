package com.hes.aichat.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

/**
 * 页面控制器 - 包含调试功能
 */
@Controller
public class PageController {

    private static final Logger logger = LoggerFactory.getLogger(PageController.class);

    /**
     * 首页 - 重定向到静态文件
     */
    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }

//    /**
//     * 聊天页面 - 详细调试版本
//     */
//    @GetMapping("/chat")
//    public String chat(HttpServletRequest request) {
//        logger.info("=== Chat访问调试 ===");
//        
//        HttpSession session = request.getSession(false);
//        logger.info("Session存在: {}", session != null);
//
//        if (session != null) {
//            logger.info("Session ID: {}", session.getId());
//            
//            // 详细检查authenticated属性
//            Object authenticatedObj = session.getAttribute("authenticated");
//            logger.info("authenticated属性原始值: {}", authenticatedObj);
//            logger.info("authenticated属性类型: {}", authenticatedObj != null ? authenticatedObj.getClass().getName() : "null");
//            logger.info("是否等于Boolean.TRUE: {}", Boolean.TRUE.equals(authenticatedObj));
//            
//            // 打印所有session属性
//            logger.info("所有session属性:");
//            java.util.Enumeration<String> names = session.getAttributeNames();
//            while (names.hasMoreElements()) {
//                String name = names.nextElement();
//                Object value = session.getAttribute(name);
//                logger.info("  {} = {} (类型: {})", name, value, value != null ? value.getClass().getName() : "null");
//            }
//            
//            // 明确的认证检查
//            if (Boolean.TRUE.equals(authenticatedObj)) {
//                logger.info("✅ 认证成功！重定向到chat.html");
//                return "redirect:/chat.html";
//            } else {
//                logger.info("❌ 认证失败！authenticated={}, 重定向到登录页面", authenticatedObj);
//                return "redirect:/login?redirect=/chat";
//            }
//        } else {
//            logger.info("❌ Session为null，重定向到登录页面");
//            return "redirect:/login?redirect=/chat";
//        }
//    }

    /**
     * 聊天页面 - 认证将由全局过滤器处理
     */
    @GetMapping("/chat")
    public String chat() {
        // 不再进行session检查
        logger.info("访问聊天页面，认证由过滤器/拦截器处理");
        return "forward:/chat.html";
    }
    
    /**
     * 手动设置认证状态 - 在PageController中实现
     */
    @GetMapping("/debug/set-auth")
    @ResponseBody
    public Map<String, Object> setAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        session.setAttribute("authenticated", true);
        session.setAttribute("userId", "test-user");
        
        logger.info("=== 在PageController中设置认证状态 ===");
        logger.info("Session ID: {}", session.getId());
        logger.info("设置 authenticated = true");
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "认证状态已设置");
        result.put("sessionId", session.getId());
        result.put("authenticated", session.getAttribute("authenticated"));
        result.put("nextStep", "现在访问 /chat 看是否跳转");
        
        return result;
    }

    /**
     * 检查session状态 - 在PageController中实现
     */
    @GetMapping("/debug/session")
    @ResponseBody
    public Map<String, Object> checkSession(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        HttpSession session = request.getSession(false);
        
        logger.info("=== PageController检查Session ===");
        logger.info("Session存在: {}", session != null);
        
        result.put("sessionExists", session != null);
        
        if (session != null) {
            result.put("sessionId", session.getId());
            result.put("authenticated", session.getAttribute("authenticated"));
            
            Map<String, Object> attributes = new HashMap<>();
            java.util.Enumeration<String> names = session.getAttributeNames();
            while (names.hasMoreElements()) {
                String name = names.nextElement();
                Object value = session.getAttribute(name);
                attributes.put(name, value);
                logger.info("Session属性 {} = {}", name, value);
            }
            result.put("attributes", attributes);
        }
        
        return result;
    }

    /**
     * 登录页面 - 重定向到静态文件
     */
    @GetMapping("/login")
    public String login() {
        logger.info("访问登录页面");
        return "forward:/login.html";
    }

    /**
     * 注册页面 - 重定向到静态文件
     */
    @GetMapping("/register")
    public String register() {
        return "forward:/register.html";
    }

    /**
     * 关于页面 - 重定向到静态文件
     */
    @GetMapping("/about")
    public String about() {
        return "forward:/about.html";
    }

    /**
     * 个人中心 - 需要认证
     */
    @GetMapping("/profile")
    public String profile(HttpServletRequest request) {
//        HttpSession session = request.getSession(false);
//        if (session == null || !Boolean.TRUE.equals(session.getAttribute("authenticated"))) {
//            return "redirect:/login?redirect=/profile";
//        }
        return "forward:/profile.html";
    }
}