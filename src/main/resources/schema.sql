-- 创建数据库
CREATE DATABASE IF NOT EXISTS ai_chat CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_chat;

-- 删除已存在的表（如果需要重新创建）
DROP TABLE IF EXISTS chat_messages;
DROP TABLE IF EXISTS chat_sessions;
DROP TABLE IF EXISTS users;

-- 用户表
CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY DEFAULT (UUID()),
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(100),
    avatar VARCHAR(500),
    role VARCHAR(20) DEFAULT 'USER',
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at DATETIME,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status)
);

-- 聊天会话表
CREATE TABLE chat_sessions (
    id VARCHAR(36) PRIMARY KEY DEFAULT (UUID()),
    title VARCHAR(200),
    user_id VARCHAR(36) NOT NULL,
    ai_provider VARCHAR(20),
    model VARCHAR(50),
    system_prompt TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active TINYINT(1) DEFAULT 1,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_updated_at (updated_at),
    INDEX idx_is_active (is_active)
);

-- 聊天消息表
CREATE TABLE chat_messages (
    id VARCHAR(36) PRIMARY KEY DEFAULT (UUID()),
    session_id VARCHAR(36) NOT NULL,
    role VARCHAR(20) NOT NULL,
    type VARCHAR(20) DEFAULT 'TEXT',
    content TEXT,
    raw_data JSON,
    token_count INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted TINYINT(1) DEFAULT 0,
    model VARCHAR(50),
    finish_reason VARCHAR(50),
    prompt_tokens INT,
    completion_tokens INT,
    total_tokens INT,
    FOREIGN KEY (session_id) REFERENCES chat_sessions(id) ON DELETE CASCADE,
    INDEX idx_session_id (session_id),
    INDEX idx_created_at (created_at),
    INDEX idx_role (role),
    INDEX idx_is_deleted (is_deleted)
);

-- 插入测试数据（密码是 "password" 的BCrypt加密）
INSERT INTO users (id, username, email, password, nickname, role, status, created_at, updated_at) 
VALUES 
('user-001', 'admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDe', '管理员', 'ADMIN', 'ACTIVE', NOW(), NOW()),
('user-002', 'testuser', 'test@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDe', '测试用户', 'USER', 'ACTIVE', NOW(), NOW());

-- 插入测试会话
INSERT INTO chat_sessions (id, title, user_id, ai_provider, model, system_prompt, created_at, updated_at, is_active)
VALUES 
('session-001', '测试对话', 'user-001', 'GEMINI', 'gemini-1.5-flash', '你是一个友善的AI助手', NOW(), NOW(), 1),
('session-002', 'Spring Boot咨询', 'user-002', 'GEMINI', 'gemini-1.5-flash', '你是一个专业的Java开发专家', NOW(), NOW(), 1);

-- 插入测试消息
INSERT INTO chat_messages (id, session_id, role, type, content, created_at, is_deleted, model, prompt_tokens, completion_tokens, total_tokens)
VALUES 
('msg-001', 'session-001', 'USER', 'TEXT', '你好，请介绍一下自己', NOW(), 0, NULL, NULL, NULL, NULL),
('msg-002', 'session-001', 'ASSISTANT', 'TEXT', '你好！我是一个AI助手，很高兴为您服务。我可以帮助您回答问题、提供建议或进行对话。有什么我可以帮助您的吗？', NOW(), 0, 'gemini-1.5-flash', 10, 30, 40),
('msg-003', 'session-002', 'USER', 'TEXT', '什么是Spring Boot？', NOW(), 0, NULL, NULL, NULL, NULL),
('msg-004', 'session-002', 'ASSISTANT', 'TEXT', 'Spring Boot是一个基于Spring框架的Java开发框架，它简化了Spring应用的配置和部署过程。主要特点包括：1. 自动配置 2. 启动器依赖 3. 内嵌服务器 4. 生产就绪特性', NOW(), 0, 'gemini-1.5-flash', 15, 50, 65);

-- 显示创建结果
SHOW TABLES;
SELECT COUNT(*) as user_count FROM users;
SELECT COUNT(*) as session_count FROM chat_sessions;
SELECT COUNT(*) as message_count FROM chat_messages;