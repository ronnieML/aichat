-- data.sql - 初始测试数据

-- 插入测试用户（密码是 "password" 的BCrypt加密）
INSERT IGNORE INTO users (id, username, email, password, nickname, role, status, created_at, updated_at) 
VALUES 
('user-001', 'admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDe', '管理员', 'ADMIN', 'ACTIVE', NOW(), NOW()),
('user-002', 'testuser', 'test@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDe', '测试用户', 'USER', 'ACTIVE', NOW(), NOW());

-- 插入测试会话
INSERT IGNORE INTO chat_sessions (id, title, user_id, ai_provider, model, system_prompt, created_at, updated_at, is_active)
VALUES 
('session-001', '测试对话', 'user-001', 'GEMINI', 'gemini-1.5-flash', '你是一个友善的AI助手', NOW(), NOW(), 1),
('session-002', 'Spring Boot咨询', 'user-002', 'GEMINI', 'gemini-1.5-flash', '你是一个专业的Java开发专家', NOW(), NOW(), 1);

-- 插入测试消息
INSERT IGNORE INTO chat_messages (id, session_id, role, type, content, created_at, is_deleted, model, prompt_tokens, completion_tokens, total_tokens)
VALUES 
('msg-001', 'session-001', 'USER', 'TEXT', '你好，请介绍一下自己', NOW(), 0, NULL, NULL, NULL, NULL),
('msg-002', 'session-001', 'ASSISTANT', 'TEXT', '你好！我是一个AI助手，很高兴为您服务。我可以帮助您回答问题、提供建议或进行对话。有什么我可以帮助您的吗？', NOW(), 0, 'gemini-1.5-flash', 10, 30, 40),
('msg-003', 'session-002', 'USER', 'TEXT', '什么是Spring Boot？', NOW(), 0, NULL, NULL, NULL, NULL),
('msg-004', 'session-002', 'ASSISTANT', 'TEXT', 'Spring Boot是一个基于Spring框架的Java开发框架，它简化了Spring应用的配置和部署过程。主要特点包括：1. 自动配置 2. 启动器依赖 3. 内嵌服务器 4. 生产就绪特性', NOW(), 0, 'gemini-1.5-flash', 15, 50, 65);