// ChatSessionMapper.java - 聊天会话Mapper接口
package com.hes.aichat.mapper;

import com.hes.aichat.entity.ChatSession;
import com.hes.aichat.enums.AIProvider;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Optional;

/**
 * 聊天会话Mapper接口
 */
@Mapper
public interface ChatSessionMapper {
    
    /**
     * 插入会话 - 如果主键冲突则忽略
     */
    @Insert("INSERT IGNORE INTO chat_sessions (id, title, user_id, ai_provider, model, system_prompt, " +
            "created_at, updated_at, is_active) VALUES " +
            "(#{id}, #{title}, #{userId}, #{aiProvider}, #{model}, #{systemPrompt}, " +
            "#{createdAt}, #{updatedAt}, #{isActive})")
    int insertSession(ChatSession session);
    
    /**
     * 插入或更新会话 - 如果主键冲突则更新标题和更新时间
     */
    @Insert("INSERT INTO chat_sessions (id, title, user_id, ai_provider, model, system_prompt, " +
            "created_at, updated_at, is_active) VALUES " +
            "(#{id}, #{title}, #{userId}, #{aiProvider}, #{model}, #{systemPrompt}, " +
            "#{createdAt}, #{updatedAt}, #{isActive}) " +
            "ON DUPLICATE KEY UPDATE " +
            "title = VALUES(title), updated_at = VALUES(updated_at)")
    int insertOrUpdateSession(ChatSession session);
    
    /**
     * 检查会话是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM chat_sessions WHERE id = #{id}")
    boolean existsById(String id);
    
    /**
     * 根据ID查询会话
     */
    @Select("SELECT * FROM chat_sessions WHERE id = #{id} AND is_active = true")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "title", column = "title"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "aiProvider", column = "ai_provider"),
        @Result(property = "model", column = "model"),
        @Result(property = "systemPrompt", column = "system_prompt"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at"),
        @Result(property = "isActive", column = "is_active")
    })
    Optional<ChatSession> findById(String id);
    
    /**
     * 根据用户ID查询活跃会话
     */
    @Select("SELECT * FROM chat_sessions WHERE user_id = #{userId} AND is_active = true ORDER BY updated_at DESC")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "title", column = "title"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "aiProvider", column = "ai_provider"),
        @Result(property = "model", column = "model"),
        @Result(property = "systemPrompt", column = "system_prompt"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at"),
        @Result(property = "isActive", column = "is_active")
    })
    List<ChatSession> findByUserId(String userId);
    
    /**
     * 根据用户和AI提供商查询会话
     */
    @Select("SELECT * FROM chat_sessions WHERE user_id = #{userId} AND ai_provider = #{aiProvider} AND is_active = true ORDER BY updated_at DESC")
    List<ChatSession> findByUserIdAndAiProvider(@Param("userId") String userId, @Param("aiProvider") AIProvider aiProvider);
    
    /**
     * 更新会话
     */
    @Update("UPDATE chat_sessions SET title = #{title}, ai_provider = #{aiProvider}, " +
            "model = #{model}, system_prompt = #{systemPrompt}, updated_at = #{updatedAt} " +
            "WHERE id = #{id}")
    int updateSession(ChatSession session);
    
    /**
     * 只更新会话标题
     */
    @Update("UPDATE chat_sessions SET title = #{title}, updated_at = NOW() WHERE id = #{id}")
    int updateSessionTitle(@Param("id") String id, @Param("title") String title);
    
    /**
     * 软删除会话
     */
    @Update("UPDATE chat_sessions SET is_active = false WHERE id = #{id}")
    int softDeleteSession(String id);
    
    /**
     * 统计用户的会话数量
     */
    @Select("SELECT COUNT(*) FROM chat_sessions WHERE user_id = #{userId} AND is_active = true")
    long countByUserId(String userId);
    
    /**
     * 根据标题搜索会话
     */
    @Select("SELECT * FROM chat_sessions WHERE user_id = #{userId} AND title LIKE CONCAT('%', #{title}, '%') AND is_active = true ORDER BY updated_at DESC")
    List<ChatSession> findByUserIdAndTitleContaining(@Param("userId") String userId, @Param("title") String title);
}