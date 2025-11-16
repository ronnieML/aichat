# 🎯 AIChat —— 基于 Spring Boot + MyBatis 的 AI 聊天演示项目

> 用于《JavaWeb 开发技术》课程教学示例

> 指导老师：**crh**

本项目是一个完整的 Java Web 应用示例，基于 **Spring Boot + MyBatis + 默认嵌入式 Tomcat** 开发，实现了一个包含用户注册、登录、会话管理、AI 对话、Token 校验等功能的教学案例。

该项目用于课堂演示 Java Web 项目规范的开发流程，包括：

* 后端控制器、业务层、持久层分层结构
* Spring Security + JWT 登录认证
* MyBatis 数据操作
* AI 服务模块封装
* 简单前端页面联动
* 完整项目结构展示（适合作为课堂演示）

学生在课程结束后可参考项目代码继续扩展，例如接入更多大语言模型、重构页面、丰富聊天功能等。

---

# 📦 项目整体架构

```
aichat
├── src/main/java
│   ├── com.hes.aichat
│   │   ├── AichatApplication.java
│   │
│   │── config/                  // 全局配置（JWT、安全、Web 配置等）
│   │
│   │── controller/              // 控制层
│   │
│   │── dto/                     // 数据传输对象（API 请求/响应）
│   │
│   │── entity/                  // 实体类（数据库映射）
│   │
│   │── enums/                   // 枚举类型
│   │
│   │── exception/               // 全局异常处理体系
│   │
│   │── mapper/                  // MyBatis Mapper 接口
│   │
│   │── service/                 // 业务逻辑与 AI 服务封装
│
├── src/main/resources
│   ├── static/                  // 页面静态文件
│   ├── templates/               // 模板文件
│   ├── application.yml          // 项目配置
│   ├── data.sql                 // 初始化测试数据
│   └── schema.sql               // 数据表结构
│
├── logs/                        // 运行日志
├── pom.xml                      // Maven 配置
└── README.md
```

# 🚀 核心功能概述

## 1. 用户账号体系

* 注册账号
* 登录并生成 JWT Token
* Token 校验中间件（Filter）
* 无权限访问的异常处理
* 密码加密（BCryptPasswordEncoder）

## 2. 聊天会话系统

* 创建聊天会话
* 向会话发送消息
* 区分用户消息、系统消息、AI消息
* 存储聊天历史
* 按会话查询消息记录

## 3. AI 聊天模块（支持多模型）

项目封装了统一接口 `AIService`，支持多模型灵活切换：

* GeminiService（Google Gemini API）
* GLMService（智谱 AI）
* 工厂模式（AIServiceFactory）管理 Provider

学生可在此模块自由扩展接入：

* OpenAI
* DeepSeek
* 百度文心一言等

## 4. 完整的三层架构

用于展示给学生：

* Controller —— 接收请求
* Service —— 业务逻辑
* Mapper —— 数据层（MyBatis）
* Entity —— 映射数据表
* DTO —— 控制输入输出
* Config —— 项目的全局安全配置
* Exception —— 全局异常处理

---

# 🧱 技术栈

| 技术                        | 用途                |
| ------------------------- | ----------------- |
| **Spring Boot 3**         | Web 应用基础框架        |
| **Spring Security + JWT** | 身份认证与 Token 鉴权    |
| **MyBatis**               | 数据持久层开发           |
| **H2 / MySQL**            | 数据库（默认 H2，适合教学演示） |
| **Maven**                 | 项目构建管理            |
| **Tomcat（默认）**            | 内嵌 Web 服务器        |
| **HTML / JS**             | 简单前端页面            |

---

# 🔧 环境要求

* JDK **17 或更高版本**
* Maven **3.6+**
* 开发工具：IntelliJ IDEA / Eclipse
* 数据库：H2（默认）或 MySQL

---

# ▶️ 启动方式

### 1. 克隆项目

```bash
git clone https://github.com/xxx/aichat.git
```

### 2. 使用 IDEA/Eclipse 打开项目（Maven 自动加载依赖）

### 3. 启动应用程序

运行：

```
AichatApplication.java
```

默认访问：

```
http://localhost:8080
```

可使用以下页面：

* `/login.html` — 用户登录
* `/register.html` — 注册账号
* `/chat.html` — AI 聊天界面
* `/profile.html` — 用户信息页

---

# 🗄️ 数据库说明

项目提供：

* `schema.sql` —— 数据表结构
* `data.sql` —— 初始化用户与样例会话

默认内置 H2 数据库，无需安装数据库，启动即可使用。
如需使用 MySQL，可在 application.yml 中修改：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/aichat?serverTimezone=UTC
    username: root
    password: xxx
```

---

# 📚 教学亮点（针对学生）

* 展示一个完整结构的 Spring Boot Web 项目
* 演示三层架构 Controller — Service — Mapper 的使用
* 演示 JWT 鉴权机制在实际项目中的应用
* 展示 MyBatis 的基础使用方式
* 配套简单前端页面，体现前后端真实数据交互
* 代码结构清晰，便于学生阅读和二次开发

---

# 🔮 学生可扩展方向（可作为课程作业）

* 接入新的大模型 API
* 新增会话标签、消息搜索等功能
* 使用 Vue / React 重写前端
* 增加 WebSocket 实时聊天功能
* 添加聊天记录导出
* 增加管理员后台

---

# 📜 License

本项目用于课堂教学与学习参考，可自由使用或扩展。
