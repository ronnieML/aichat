package com.hes.aichat.config;

import com.hes.aichat.service.JwtTokenService;
import com.hes.aichat.service.UserService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.core.annotation.Order;
import org.springframework.core.Ordered;  
import java.io.IOException;
import java.io.Serial;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * JWT Authentication Filter for Spring Boot 3.x
 *
 * This filter intercepts all incoming HTTP requests to validate the JWT token present in the
 * 'Authorization' header. If the token is valid, it sets up the Spring Security context.
 *
 * @version 1.1 (Refined)
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    // --- Constants ---
    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/refresh",
            "/login",
            "/register",
            "/error",
            "/favicon.ico",
            "/css/",
            "/js/",
            "/images/",
            "/.well-known/"
    );

    private final JwtTokenService jwtTokenService;
    private final UserService userService;

    /**
     * Recommended: Use constructor injection for dependencies.
     * It improves testability and ensures that dependencies are not null.
     */
    @Autowired
    public JwtAuthenticationFilter(JwtTokenService jwtTokenService, UserService userService) {
        this.jwtTokenService = jwtTokenService;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                  @NonNull HttpServletResponse response,
                                  @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String requestPath = request.getRequestURI();
        final String requestId = java.util.UUID.randomUUID().toString().substring(0, 6);


        // 1. 公开路径时，跳过JWT验证
        if (isPublicPath(requestPath)) {
            logger.trace("公开路径时，[{}] 跳过JWT验证: {}", requestId, requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 2. Extract JWT from request header
            String token = getJwtFromRequest(request);
            if (!StringUtils.hasText(token)) {
                logger.debug("[{}] 未找到JWT Token，路径: {}", requestId, requestPath);
                filterChain.doFilter(request, response);
                return;
            }
            
            logger.debug("[{}] 开始验证JWT Token", requestId);
            // 3. Validate the token
            if (jwtTokenService.validateToken(token)) {
                // 4. 抽取用户id和安全上下文
                String userId = jwtTokenService.getUserIdFromToken(token);
                // Ensure context is clean and user ID is present before proceeding
                if (StringUtils.hasText(userId) && SecurityContextHolder.getContext().getAuthentication() == null) {
                    try {
						UserDetails userDetails = userService.loadUserByUsername(userId);
						if (userDetails != null) {
						    setAuthenticationContext(userDetails, userId, request);
						    logger.debug("[{}] ✅ 认证成功，用户ID: {}", requestId, userId);
						} else {
						    logger.warn("[{}] ❌ 用户不存在，用户ID: {}", requestId, userId);
						    // 清理可能的脏认证状态
						    SecurityContextHolder.clearContext();
						}
					} catch (Exception e) {
						logger.error("[{}] ❌ 加载用户详情失败，用户ID: {}", requestId, userId, e);
	                    SecurityContextHolder.clearContext();
					}
                } else {
                   	logger.warn("[{}] ❌ Token验证失败，请求路径: {}", requestId, requestPath);
                    SecurityContextHolder.clearContext();
                }
            }
        } catch (ExpiredJwtException ex) {
           	logger.warn("[{}] Token已过期: {}", requestId, ex.getMessage());
            SecurityContextHolder.clearContext();
            // 可选：设置特殊的attribute供JwtAuthenticationEntryPoint使用
            request.setAttribute("jwt.expired", true);
        } catch (JwtException ex) {
            	logger.warn("[{}] JWT异常: {} - {}", requestId, ex.getClass().getSimpleName(), ex.getMessage());
            SecurityContextHolder.clearContext();
            request.setAttribute("jwt.invalid", true);
        } catch (Exception e) {
          	logger.error("[{}] JWT过滤器异常", requestId, e);
            SecurityContextHolder.clearContext();
            request.setAttribute("jwt.error", true);
        }
        // 🔍 添加认证状态日志
        boolean isAuthenticated = SecurityContextHolder.getContext().getAuthentication() != null;
        logger.debug("[{}] 过滤器处理完成，认证状态: {}, 继续处理: {}", 
                    requestId, isAuthenticated ? "已认证" : "未认证", requestPath);

        filterChain.doFilter(request, response);
    }

    /**
     * Sets the user authentication details in the Spring Security context.
     */
//    private void setAuthenticationContext(UserDetails userDetails, String userId, HttpServletRequest request) {
//        UserIdAuthenticationToken authentication = new UserIdAuthenticationToken(
//                userId,
//                userDetails,
//                userDetails.getAuthorities()
//        );
//        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//    }
    private void setAuthenticationContext(UserDetails userDetails, String userId, HttpServletRequest request) {
        // 🚨 删除原有的3行代码，替换为以下调试增强版本：
        
        logger.info("🔧 [CRITICAL] ========== 开始设置认证上下文 ==========");
        logger.info("🔧 [CRITICAL] 用户ID: {}", userId);
        logger.info("🔧 [CRITICAL] UserDetails: {}", userDetails != null ? userDetails.getUsername() : "null");
        
        if (userDetails == null) {
            logger.error("🔧 [CRITICAL] ❌ UserDetails为null，认证设置失败");
            return;
        }
        
        // 🚨 关键检查：用户权限
        Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
        logger.info("🔧 [CRITICAL] 原始权限: {}", authorities);
        logger.info("🔧 [CRITICAL] 权限数量: {}", authorities != null ? authorities.size() : 0);
        logger.info("🔧 [CRITICAL] 用户启用状态: {}", userDetails.isEnabled());
        
        // 🚨 修复权限为空的问题
        if (authorities == null || authorities.isEmpty()) {
            logger.warn("🔧 [CRITICAL] ⚠️ 权限为空，添加默认权限");
            authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
        }
        
        // 🚨 创建认证Token
        logger.info("🔧 [CRITICAL] 创建UserIdAuthenticationToken...");
        UserIdAuthenticationToken authentication = new UserIdAuthenticationToken(
                userId,
                userDetails,
                authorities
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        
        logger.info("🔧 [CRITICAL] Token创建完成:");
        logger.info("🔧 [CRITICAL]   isAuthenticated(): {}", authentication.isAuthenticated());
        
        // 🚨 设置到SecurityContext
        logger.info("🔧 [CRITICAL] 设置到SecurityContext...");
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // 🚨 立即验证设置结果
        Authentication check = SecurityContextHolder.getContext().getAuthentication();
        logger.info("🔧 [CRITICAL] ========== 认证设置结果验证 ==========");
        if (check == null) {
            logger.error("🔧 [CRITICAL] ❌❌❌ 认证对象为null！设置失败！");
        } else {
            logger.info("🔧 [CRITICAL] 认证对象类型: {}", check.getClass().getSimpleName());
            logger.info("🔧 [CRITICAL] isAuthenticated(): {}", check.isAuthenticated());
            logger.info("🔧 [CRITICAL] getName(): {}", check.getName());
            
            if (check.isAuthenticated()) {
                logger.info("🔧 [CRITICAL] ✅✅✅ 认证设置成功！");
            } else {
                logger.error("🔧 [CRITICAL] ❌❌❌ 认证对象存在但isAuthenticated()=false！");
            }
        }
        logger.info("🔧 [CRITICAL] ========================================");
    }

    /**
     * Checks if the request path is a public path that should bypass JWT validation.
     */
    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    /**
     * Extracts the JWT from the 'Authorization' header of the request.
     * @return The token string or null if not found.
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        final String bearerToken = request.getHeader(AUTH_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    /**
     * Custom Authentication class that uses the user ID as the principal's name.
     */
    public static class UserIdAuthenticationToken extends UsernamePasswordAuthenticationToken {
    	
    	/**
         * A unique version identifier for this serializable class.
         * This prevents InvalidClassException during deserialization if the class structure changes.
         */
        @Serial
        private static final long serialVersionUID = 1L; // Series
  
        private final String userId;

        public UserIdAuthenticationToken(String userId, UserDetails userDetails,
                                       java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> authorities) {
            super(userDetails, null, authorities);
            this.userId = userId;
        }

        @Override
        public String getName() {
            return this.userId; // Return user ID instead of username
        }

        public String getUserId() {
            return this.userId;
        }

        public String getUsername() {
            return ((UserDetails) this.getPrincipal()).getUsername();
        }
    }
    
}




