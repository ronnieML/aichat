package com.hes.aichat.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    /**
     * 配置视图控制器 - 重定向到静态文件
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 错误页面重定向到静态文件
        registry.addRedirectViewController("/error", "/error.html");
        registry.addRedirectViewController("/403", "/error.html?error=403");
        registry.addRedirectViewController("/404", "/error.html?error=404");
        registry.addRedirectViewController("/500", "/error.html?error=500");
    }
}