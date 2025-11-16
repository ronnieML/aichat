package com.hes.aichat.mapper;

import com.hes.aichat.entity.ChatMessage;
import com.hes.aichat.enums.MessageRole;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 聊天消息Mapper接口
 */
@Mapper
public interface ChatMessageMapper {
    
    /**
     * 插入消息
     */
    @Insert("INSERT INTO chat_messages (id, session_id, role, type, content, raw_data, " +
            "token_count, created_at, is_deleted, model, finish_reason, prompt_tokens, " +
            "completion_tokens, total_tokens) VALUES " +
            "(#{id}, #{sessionId}, #{role}, #{type}, #{content}, #{rawData}, " +
            "#{tokenCount}, #{createdAt}, #{isDeleted}, #{model}, #{finishReason}, " +
            "#{promptTokens}, #{completionTokens}, #{totalTokens})")
    void insertMessage(ChatMessage message);
    
    /**
     * 根据ID查询消息
     */
    @Select("SELECT * FROM chat_messages WHERE id = #{id} AND is_deleted = false")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "sessionId", column = "session_id"),
        @Result(property = "role", column = "role"),
        @Result(property = "type", column = "type"),
        @Result(property = "content", column = "content"),
        @Result(property = "rawData", column = "raw_data"),
        @Result(property = "tokenCount", column = "token_count"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "isDeleted", column = "is_deleted"),
        @Result(property = "model", column = "model"),
        @Result(property = "finishReason", column = "finish_reason"),
        @Result(property = "promptTokens", column = "prompt_tokens"),
        @Result(property = "completionTokens", column = "completion_tokens"),
        @Result(property = "totalTokens", column = "total_tokens")
    })
    ChatMessage findById(String id);
    
    /**
     * 根据会话ID查询消息列表
     */
    @Select("SELECT * FROM chat_messages WHERE session_id = #{sessionId} AND is_deleted = false ORDER BY created_at ASC")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "sessionId", column = "session_id"),
        @Result(property = "role", column = "role"),
        @Result(property = "type", column = "type"),
        @Result(property = "content", column = "content"),
        @Result(property = "rawData", column = "raw_data"),
        @Result(property = "tokenCount", column = "token_count"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "isDeleted", column = "is_deleted"),
        @Result(property = "model", column = "model"),
        @Result(property = "finishReason", column = "finish_reason"),
        @Result(property = "promptTokens", column = "prompt_tokens"),
        @Result(property = "completionTokens", column = "completion_tokens"),
        @Result(property = "totalTokens", column = "total_tokens")
    })
    List<ChatMessage> findBySessionId(String sessionId);
    
    /**
     * 根据角色查询消息
     */
    @Select("SELECT * FROM chat_messages WHERE session_id = #{sessionId} AND role = #{role} AND is_deleted = false ORDER BY created_at ASC")
    List<ChatMessage> findBySessionIdAndRole(@Param("sessionId") String sessionId, @Param("role") MessageRole role);
    
    /**
     * 更新消息
     */
    @Update("UPDATE chat_messages SET content = #{content}, raw_data = #{rawData}, " +
            "token_count = #{tokenCount}, model = #{model}, finish_reason = #{finishReason}, " +
            "prompt_tokens = #{promptTokens}, completion_tokens = #{completionTokens}, " +
            "total_tokens = #{totalTokens} WHERE id = #{id}")
    void updateMessage(ChatMessage message);
    
    /**
     * 软删除消息
     */
    @Update("UPDATE chat_messages SET is_deleted = true WHERE id = #{id}")
    void softDeleteMessage(String id);
    
    /**
     * 批量软删除会话的所有消息
     */
    @Update("UPDATE chat_messages SET is_deleted = true WHERE session_id = #{sessionId}")
    void softDeleteAllMessagesBySessionId(String sessionId);
    
    /**
     * 统计会话的消息数量
     */
    @Select("SELECT COUNT(*) FROM chat_messages WHERE session_id = #{sessionId} AND is_deleted = false")
    long countBySessionId(String sessionId);
    
    /**
     * 搜索消息
     */
    @Select("SELECT * FROM chat_messages WHERE session_id = #{sessionId} AND content LIKE CONCAT('%', #{keyword}, '%') AND is_deleted = false ORDER BY created_at DESC")
    List<ChatMessage> searchMessagesByKeyword(@Param("sessionId") String sessionId, @Param("keyword") String keyword);
    
    /**
     * 统计用户使用的总Token数
     */
    @Select("SELECT COALESCE(SUM(total_tokens), 0) FROM chat_messages cm " +
            "JOIN chat_sessions cs ON cm.session_id = cs.id " +
            "WHERE cs.user_id = #{userId} AND cm.total_tokens IS NOT NULL AND cm.is_deleted = false")
    long sumTotalTokensByUserId(String userId);
}