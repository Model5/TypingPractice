# 打字练习 TypingPractice

基于 Spring Boot + Vue 3 的前后端分离打字练习网站。

## 技术栈
- 后端：Spring Boot 4 + MyBatis-Plus + MySQL + JWT
- 前端：Vue 3 + Vite + Pinia + Vue Router + GSAP

## 功能
- 用户注册/登录（JWT 认证）
- 关卡练习、自由练习、WPM 统计
- 成绩保存、排行榜、个人主页
- 管理后台（用户管理、封号）

## 本地启动
1. 建库：`CREATE DATABASE typing_login DEFAULT CHARSET=utf8mb4;`
2. 执行 `sql/init.sql` 建表
3. 后端：`mvn spring-boot:run`
4. 前端：`cd typing-practice-frontend && npm install && npm run dev`
5. 访问 `http://localhost:5173`

## 接口文档
启动后访问 `http://localhost:8080/doc.html`