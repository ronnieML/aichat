package com.hes.aichat.service;

import com.hes.aichat.dto.AuthRequest;
import com.hes.aichat.dto.AuthResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

/**
 * 认证服务类
 * 专门处理用户登录认证逻辑，与UserService分离
 * 减少UserService的职责，提高代码可维护性
 */
@Service
public class AuthenticationService {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    
    // 移除了@Autowired，因为使用构造器注入时不需要
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    
    
    
    public AuthenticationService(AuthenticationManager authenticationManager,
                               UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
    }

    /**
     * 处理用户登录认证
     * 使用Spring Security的AuthenticationManager进行认证
     */
    public AuthResponse authenticate(AuthRequest request) {
        try {
            logger.debug("开始认证用户: {}", request.getUsername());

            // 验证请求
            if (!request.isValidLoginRequest()) {
                return AuthResponse.error("登录信息不完整");
            }

            // 使用Spring Security进行认证
            
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getUsername(),
                    request.getPassword()
                )
            );

            // 认证成功，委托给UserService处理后续逻辑
            return userService.login(request);

        } catch (AuthenticationException e) {
            logger.warn("用户认证失败: {} - {}", request.getUsername(), e.getMessage());
            return AuthResponse.error("用户名或密码错误");
        } catch (Exception e) {
            logger.error("认证过程中发生异常", e);
            return AuthResponse.error("登录失败，请稍后重试");
        }
    }

    /**
     * 处理用户注册
     * 委托给UserService处理
     */
    public AuthResponse register(AuthRequest request) {
        logger.debug("开始注册用户: {}", request.getUsername());
        return userService.register(request);
    }

    /**
     * 处理Token刷新
     * 委托给UserService处理
     */
    public AuthResponse refreshToken(String refreshToken) {
        logger.debug("开始刷新Token");
        return userService.refreshToken(refreshToken);
    }
}