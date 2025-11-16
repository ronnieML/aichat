// UserMapper.java - 用户Mapper接口
package com.hes.aichat.mapper;

import com.hes.aichat.entity.User;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional; // Add this import

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    
    /**
     * 插入用户
     */
    @Insert("INSERT INTO users (id, username, email, password, nickname, avatar, role, status, " +
            "created_at, updated_at, last_login_at) VALUES " +
            "(#{id}, #{username}, #{email}, #{password}, #{nickname}, #{avatar}, #{role}, #{status}, " +
            "#{createdAt}, #{updatedAt}, #{lastLoginAt})")
    void insertUser(User user);
    
    /**
     * 根据ID查询用户
     */
    @Select("SELECT * FROM users WHERE id = #{id}")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "username", column = "username"),
        @Result(property = "email", column = "email"),
        @Result(property = "password", column = "password"),
        @Result(property = "nickname", column = "nickname"),
        @Result(property = "avatar", column = "avatar"),
        @Result(property = "role", column = "role"),
        @Result(property = "status", column = "status"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at"),
        @Result(property = "lastLoginAt", column = "last_login_at")
    })
    Optional<User> findById(String id);
    
    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    Optional<User> findByUsername(String username);
    
    /**
     * 根据邮箱查询用户
     */
    @Select("SELECT * FROM users WHERE email = #{email}")
    Optional<User> findByEmail(String email);
    
    /**
     * 根据用户名或邮箱查询用户
     */
    @Select("SELECT * FROM users WHERE username = #{usernameOrEmail} OR email = #{usernameOrEmail}")
    Optional<User> findByUsernameOrEmail(String usernameOrEmail);
    
    /**
     * 检查用户名是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM users WHERE username = #{username}")
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM users WHERE email = #{email}")
    boolean existsByEmail(String email);
    
    /**
     * 更新用户
     */
    @Update("UPDATE users SET username = #{username}, email = #{email}, nickname = #{nickname}, " +
            "avatar = #{avatar}, role = #{role}, status = #{status}, updated_at = #{updatedAt} " +
            "WHERE id = #{id}")
    void updateUser(User user);
    
    /**
     * 更新用户最后登录时间
     */
    @Update("UPDATE users SET last_login_at = #{loginTime} WHERE id = #{userId}")
    void updateLastLoginTime(@Param("userId") String userId, @Param("loginTime") LocalDateTime loginTime);
    
    /**
     * 查找活跃用户
     */
    @Select("SELECT * FROM users WHERE status = #{status}")
    List<User> findByStatus(User.UserStatus status);
    
    /**
     * 统计用户总数
     */
    @Select("SELECT COUNT(*) FROM users WHERE status = #{status}")
    long countByStatus(User.UserStatus status);
}