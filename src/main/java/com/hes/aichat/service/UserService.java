package com.hes.aichat.service;

import com.hes.aichat.dto.AuthRequest;
import com.hes.aichat.dto.AuthResponse;
import com.hes.aichat.entity.User;
import com.hes.aichat.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 用户认证服务 - 实现UserDetailsService接口以支持Spring Security
 */
@Service
@Transactional
public class UserService implements UserDetailsService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    // 使用@Autowired注解注入，避免构造函数循环依赖
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenService jwtTokenService;
    
    /**
     * Spring Security UserDetailsService接口实现
     * 根据用户名、邮箱或用户ID加载用户详情
     */
    @Override
    public UserDetails loadUserByUsername(String usernameOrEmailOrId) throws UsernameNotFoundException {
        logger.debug("加载用户详情: {}", usernameOrEmailOrId);
        
        Optional<User> userOpt;
        
        // 首先尝试按ID查找（JWT认证时传入的是用户ID）
        userOpt = userMapper.findById(usernameOrEmailOrId);
        
        // 如果按ID找不到，再按用户名或邮箱查找
        if (!userOpt.isPresent()) {
            userOpt = userMapper.findByUsernameOrEmail(usernameOrEmailOrId);
        }
        
        if (!userOpt.isPresent()) {
            logger.warn("用户不存在: {}", usernameOrEmailOrId);
            throw new UsernameNotFoundException("用户不存在: " + usernameOrEmailOrId);
        }
        
        User user = userOpt.get();
        
        // 检查用户状态
        if (user.getStatus() != User.UserStatus.ACTIVE) {
            logger.warn("用户账户已被禁用: {}", usernameOrEmailOrId);
            throw new UsernameNotFoundException("账户已被禁用: " + usernameOrEmailOrId);
        }
        
        // 构建权限列表
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        
        // 返回Spring Security的UserDetails实现
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(user.getStatus() != User.UserStatus.ACTIVE)
                .credentialsExpired(false)
                .disabled(user.getStatus() != User.UserStatus.ACTIVE)
                .build();
    }
    
    /**
     * 用户注册
     */
    public AuthResponse register(AuthRequest request) {
        try {
            // 验证请求
            if (!request.isValidRegisterRequest()) {
                return AuthResponse.error("注册信息不完整");
            }
            
            // 检查用户名是否已存在
            if (userMapper.existsByUsername(request.getUsername())) {
                return AuthResponse.error("用户名已存在");
            }
            
            // 检查邮箱是否已存在
            if (userMapper.existsByEmail(request.getEmail())) {
                return AuthResponse.error("邮箱已被注册");
            }
            
            // 创建新用户
            User user = new User();
            user.setId(UUID.randomUUID().toString()); // 生成UUID
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            
            userMapper.insertUser(user);
            
            // 生成Token
            String token = jwtTokenService.generateToken(user);
            String refreshToken = jwtTokenService.generateRefreshToken(user);
            
            // 构建用户信息
            AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                user.getId(), user.getUsername(), user.getEmail(), user.getNickname()
            );
            userInfo.setRole(user.getRole().name());
            
            return AuthResponse.success(token, refreshToken, 3600000L, userInfo);
            
        } catch (Exception e) {
            logger.error("用户注册失败", e);
            return AuthResponse.error("注册失败: " + e.getMessage());
        }
    }
    
    /**
     * 用户登录
     */
    public AuthResponse login(AuthRequest request) {
        try {
            // 验证请求
            if (!request.isValidLoginRequest()) {
                return AuthResponse.error("登录信息不完整");
            }
            
            // 查找用户
            Optional<User> userOpt = userMapper.findByUsernameOrEmail(request.getUsername());
            if (!userOpt.isPresent()) {
                return AuthResponse.error("用户不存在");
            }
            
            User user = userOpt.get();
            
            // 验证密码
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                return AuthResponse.error("密码错误");
            }
            
            // 检查用户状态
            if (user.getStatus() != User.UserStatus.ACTIVE) {
                return AuthResponse.error("账户已被禁用");
            }
            
            // 更新最后登录时间
            user.setLastLoginAt(LocalDateTime.now());
            userMapper.updateLastLoginTime(user.getId(), LocalDateTime.now());
            
            // 生成Token
            String token = jwtTokenService.generateToken(user);
            String refreshToken = jwtTokenService.generateRefreshToken(user);
            
            // 构建用户信息
            AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                user.getId(), user.getUsername(), user.getEmail(), user.getNickname()
            );
            userInfo.setRole(user.getRole().name());
            userInfo.setAvatar(user.getAvatar());
            
            long expiresIn = request.isRememberMe() ? 7200000L : 3600000L; // 2小时或1小时
            
            return AuthResponse.success(token, refreshToken, expiresIn, userInfo);
            
        } catch (Exception e) {
            logger.error("用户登录失败", e);
            return AuthResponse.error("登录失败: " + e.getMessage());
        }
    }
    
    /**
     * 刷新Token
     */
    public AuthResponse refreshToken(String refreshToken) {
        try {
            if (!jwtTokenService.validateRefreshToken(refreshToken)) {
                return AuthResponse.error("无效的刷新令牌");
            }
            
            String userId = jwtTokenService.getUserIdFromToken(refreshToken);
            Optional<User> userOpt = userMapper.findById(userId);
            
            if (!userOpt.isPresent()) {
                return AuthResponse.error("用户不存在");
            }
            
            User user = userOpt.get();
            String newToken = jwtTokenService.generateToken(user);
            String newRefreshToken = jwtTokenService.generateRefreshToken(user);
            
            AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                user.getId(), user.getUsername(), user.getEmail(), user.getNickname()
            );
            
            return AuthResponse.success(newToken, newRefreshToken, 3600000L, userInfo);
            
        } catch (Exception e) {
            logger.error("刷新Token失败", e);
            return AuthResponse.error("刷新Token失败");
        }
    }
    
    /**
     * 根据ID查找用户
     */
    public Optional<User> findById(String userId) {
        return userMapper.findById(userId);
    }
    
    /**
     * 根据用户名查找用户
     */
    public Optional<User> findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    /**
     * 根据用户名或邮箱查找用户
     */
    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        return userMapper.findByUsernameOrEmail(usernameOrEmail);
    }
}