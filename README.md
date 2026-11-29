# 打字练习 TypingPractice

一个前后端分离的在线打字练习平台，支持关卡练习、自由练习、成绩统计、排行榜、个人档案和管理后台。

## 技术栈

| 层 | 技术 |
| :--- | :--- |
| 后端 | Spring Boot 4.1.2、MyBatis-Plus 3.5.18、MySQL、JWT (jjwt 0.12.6)、Spring Security Crypto (BCrypt) |
| 前端 | Vue 3、Vite 8、Pinia、Vue Router 4、Axios、GSAP |
| 文档 | SpringDoc OpenAPI 3 + Knife4j |
| 监控 | Spring Boot Actuator + Micrometer Prometheus |
| 日志 | Logback 1.6.6（dev 控制台 / prod 异步文件） |

## 功能

- **用户认证**：注册、登录、JWT token 认证，密码 BCrypt 加密
- **关卡练习**：6 个关卡，难度递进（简单 → 中等 → 困难），通关解锁下一关
- **自由练习**：从已解锁关卡的文本库随机出题
- **成绩统计**：实时 WPM、准确率、用时，综合分 `score = round(wpm * accuracy / 100)`
- **排行榜**：每用户取最高分，TOP 50
- **个人档案**：头像上传（前端 Canvas 压缩）、修改昵称、修改密码、注销账号
- **管理后台**：用户列表、角色修改、封禁/解封，仅 ADMIN 角色可访问
- **公开主页**：查看任意用户的头像、最佳成绩、最近记录

## 目录结构
TypingPracticeDev/
├── TypingPractice/ 后端 Spring Boot
│ ├── src/main/java/org/mont/typingpractice/
│ │ ├── annotation/ 自定义注解（@RequireRole）
│ │ ├── common/ 统一响应 Result
│ │ ├── config/ Security / WebMvc / OpenApi / CORS
│ │ ├── controller/ Auth / User / Practice / Admin
│ │ ├── dto/ 请求/响应 DTO
│ │ ├── entity/ SysUser / PracticeRecord
│ │ ├── exception/ GlobalExceptionHandler
│ │ ├── interceptor/ JwtInterceptor
│ │ ├── mapper/ MyBatis-Plus Mapper
│ │ ├── service/ 业务逻辑
│ │ └── util/ JwtUtil
│ └── src/main/resources/
│ ├── application.yaml
│ ├── logback-spring.xml
│ └── static/
└── typing-practice-frontend/ 前端 Vue 3
├── src/
│ ├── api/ Axios 封装 + 接口定义
│ ├── assets/styles/ 分离的 CSS
│ ├── components/ Loading、HistoryList
│ ├── composables/ useLogin / usePractice / useLevelProgress 等
│ ├── data/ 关卡文本数据
│ ├── router/ 路由 + 守卫
│ ├── stores/ Pinia（auth）
│ └── views/ Login / Register / Levels / Practice / Profile / Leaderboard / PublicProfile / Admin
└── vite.config.js

## 本地启动

### 环境要求

- JDK 17+（项目使用 JDK 26 开发）
- Node.js 18+
- MySQL 8.0+

### 1. 建库建表

```sql
CREATE DATABASE typing_login DEFAULT CHARSET=utf8mb4;
USE typing_login;

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(32) NOT NULL UNIQUE,
    password VARCHAR(64) NOT NULL,
    nickname VARCHAR(64) DEFAULT NULL,
    avatar VARCHAR(255) DEFAULT NULL,
    role VARCHAR(16) NOT NULL DEFAULT 'USER',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE practice_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    wpm INT NOT NULL,
    accuracy INT NOT NULL,
    duration INT NOT NULL,
    total_chars INT NOT NULL,
    wrong_chars INT DEFAULT 0,
    score INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;