package com.hes.aichat.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hes.aichat.entity.User;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT Token服务
 * 处理JWT Token的生成、验证和解析
 */
@Service
public class JwtTokenService {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtTokenService.class);
    
    @Value("${jwt.secret:mySecretKey12345678901234567890123456789012345678901234567890}")
    private String secretKey;
    
    @Value("${jwt.expiration:3600000}") // 1小时，修复数字格式
    private long jwtExpiration;
    
    @Value("${jwt.refresh-expiration:604800000}") // 7天
    private long refreshExpiration;
    
    /**
     * 获取签名密钥 - 明确使用HS384算法
     */
    private SecretKey getSigningKey() {
        // 确保密钥长度足够支持HS384算法（至少48字节）
        byte[] keyBytes = secretKey.getBytes();
        if (keyBytes.length < 48) {
            logger.warn("密钥长度不足，当前长度: {}，HS384至少需要48字节", keyBytes.length);
            // 补充密钥长度
            byte[] paddedKey = new byte[48];
            System.arraycopy(keyBytes, 0, paddedKey, 0, keyBytes.length);
            // 用原密钥重复填充
            for (int i = keyBytes.length; i < 48; i++) {
                paddedKey[i] = keyBytes[i % keyBytes.length];
            }
            return Keys.hmacShaKeyFor(paddedKey);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * 生成访问Token - 明确指定HS384算法
     */
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        
        logger.debug("生成Token - 用户: {}, 有效期: {}分钟", user.getUsername(), jwtExpiration / 60000);
        
        return Jwts.builder()
                .subject(user.getId())  // 使用用户ID作为subject
                .claim("username", user.getUsername())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .claim("type", "access")  // Token类型标识
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey(), Jwts.SIG.HS384) // 明确指定算法
                .compact();
    }
    
    /**
     * 生成刷新Token
     */
    public String generateRefreshToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshExpiration);
        
        return Jwts.builder()
                .subject(user.getId())
                .claim("type", "refresh")  // 刷新Token标识
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey(), Jwts.SIG.HS384) // 明确指定算法
                .compact();
    }
    
    
    
    /**
     * 验证refresh Token - 增强错误处理和日志
     */
 // 在 JwtTokenService 中添加专门验证refresh token的方法
    public boolean validateRefreshToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            logger.debug("Refresh token为空");
            return false;
        }
        
        try {
            logger.debug("开始验证Refresh Token，长度: {}", token.length());
            
            Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
            
            // 详细验证日志
            Date expiration = claims.getExpiration();
            Date now = new Date();
            String userId = claims.getSubject();
            String type = claims.get("type", String.class);
            
            logger.debug("Refresh Token解析成功:");
            logger.debug("  用户ID: {}", userId);
            logger.debug("  Token类型: {}", type);
            logger.debug("  签发时间: {}", claims.getIssuedAt());
            logger.debug("  过期时间: {}", expiration);
            logger.debug("  当前时间: {}", now);
            logger.debug("  剩余时间: {}秒", (expiration.getTime() - now.getTime()) / 1000);
            
            // 验证过期时间
            if (expiration.before(now)) {
                logger.warn("Refresh Token已过期，过期时间: {}, 当前时间: {}", expiration, now);
                return false;
            }
            
            // 验证Token类型 - 这里期望refresh类型
            if (!"refresh".equals(type)) {
                logger.warn("Token类型不正确，期望: refresh, 实际: {}", type);
                return false;
            }
            
            logger.debug("✅ Refresh Token验证成功");
            return true;
            
        } catch (ExpiredJwtException e) {
            logger.warn("❌ Refresh Token已过期: 过期时间={}, 当前时间={}", 
                       e.getClaims().getExpiration(), new Date());
            return false;
        } catch (Exception e) {
            logger.error("❌ Refresh Token验证出现错误: ", e);
            return false;
        }
    }
    
    
    /**
     * 验证Token - 增强错误处理和日志
     */
    public boolean validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            logger.debug("Token为空");
            return false;
        }
        
        try {
            logger.debug("开始验证JWT Token，长度: {}", token.length());
            
            Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
            
            // 详细验证日志
            Date expiration = claims.getExpiration();
            Date now = new Date();
            String userId = claims.getSubject();
            String type = claims.get("type", String.class);
            
            logger.debug("Token解析成功:");
            logger.debug("  用户ID: {}", userId);
            logger.debug("  Token类型: {}", type);
            logger.debug("  签发时间: {}", claims.getIssuedAt());
            logger.debug("  过期时间: {}", expiration);
            logger.debug("  当前时间: {}", now);
            logger.debug("  剩余时间: {}秒", (expiration.getTime() - now.getTime()) / 1000);
            
            // 验证过期时间
            if (expiration.before(now)) {
                logger.warn("Token已过期，过期时间: {}, 当前时间: {}", expiration, now);
                return false;
            }
            
            // 验证Token类型
            if (!"access".equals(type)) {
                logger.warn("Token类型不正确，期望: access, 实际: {}", type);
                return false;
            }
            
            logger.debug("✅ Token验证成功");
            return true;
            
        } catch (ExpiredJwtException e) {
            logger.warn("❌ Token已过期: 过期时间={}, 当前时间={}", 
                       e.getClaims().getExpiration(), new Date());
            return false;
        } catch (UnsupportedJwtException e) {
            logger.warn("❌ 不支持的JWT Token: {}", e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            logger.warn("❌ JWT Token格式错误: {}", e.getMessage());
            return false;
        } catch (io.jsonwebtoken.security.SignatureException e) {
            logger.warn("❌ JWT签名验证失败: {}", e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            logger.warn("❌ JWT Token参数错误: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            logger.error("❌ JWT Token验证出现未知错误: ", e);
            return false;
        }
    }
    
 
    /**
     * 从Token中获取用户ID - 增强错误处理
     */
    public String getUserIdFromToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            logger.debug("Token为空，无法获取用户ID");
            return null;
        }
        
        try {
            Claims claims = Jwts.parser()
                                .verifyWith(getSigningKey())
                                .build()
                                .parseSignedClaims(token)
                                .getPayload();
            
            String userId = claims.getSubject();
            logger.debug("从Token中提取用户ID: {}", userId);
            return userId;
            
        } catch (ExpiredJwtException e) {
            logger.debug("Token已过期，但仍可获取用户ID: {}", e.getClaims().getSubject());
            return e.getClaims().getSubject(); // 即使过期也返回用户ID，用于日志记录
        } catch (Exception e) {
            logger.warn("无法从Token中获取用户ID: {} - {}", e.getClass().getSimpleName(), e.getMessage());
            return null;
        }
    }
    
    /**
     * 从Token中获取用户名
     */
    public String getUsernameFromToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            
            String username = claims.get("username", String.class);
            logger.debug("从Token中提取用户名: {}", username);
            return username;
            
        } catch (Exception e) {
            logger.debug("无法从Token中获取用户名: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 从Token中获取用户角色
     */
    public String getRoleFromToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            
            return claims.get("role", String.class);
            
        } catch (Exception e) {
            logger.debug("无法从Token中获取用户角色: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 检查Token是否过期
     */
    public boolean isTokenExpired(String token) {
        if (token == null || token.trim().isEmpty()) {
            return true;
        }
        
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            
            boolean expired = claims.getExpiration().before(new Date());
            logger.debug("Token过期检查: {}", expired ? "已过期" : "未过期");
            return expired;
            
        } catch (ExpiredJwtException e) {
            logger.debug("Token已过期");
            return true;
        } catch (Exception e) {
            logger.debug("检查Token过期状态时发生错误，视为已过期: {}", e.getMessage());
            return true;
        }
    }
    
    /**
     * 获取Token的剩余有效时间（毫秒）
     */
    public long getTokenRemainingTime(String token) {
        if (token == null || token.trim().isEmpty()) {
            return 0;
        }
        
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            
            Date expiration = claims.getExpiration();
            long remaining = expiration.getTime() - System.currentTimeMillis();
            return Math.max(0, remaining);
            
        } catch (Exception e) {
            logger.debug("获取Token剩余时间失败: {}", e.getMessage());
            return 0;
        }
    }
    
    /**
     * 检查Token类型（access或refresh）
     */
    public String getTokenType(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            
            return claims.get("type", String.class);
            
        } catch (Exception e) {
            logger.debug("获取Token类型失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 验证是否为刷新Token
     */
    public boolean isRefreshToken(String token) {
        return "refresh".equals(getTokenType(token));
    }
    
    /**
     * 验证是否为访问Token
     */
    public boolean isAccessToken(String token) {
        return "access".equals(getTokenType(token));
    }
    
    /**
     * 调试方法：解析Token信息（不验证签名）
     */
    public void debugTokenInfo(String token) {
        if (token == null || token.trim().isEmpty()) {
            logger.info("Token为空");
            return;
        }
        
        try {
            // 只解析，不验证签名
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                logger.warn("Token格式不正确，应该有3部分，实际: {}", parts.length);
                return;
            }
            
            // 解析header
            String header = new String(java.util.Base64.getUrlDecoder().decode(parts[0]));
            logger.info("Token Header: {}", header);
            
            // 解析payload
            String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
            logger.info("Token Payload: {}", payload);
            
        } catch (Exception e) {
            logger.error("调试Token信息失败: {}", e.getMessage());
        }
    }
}