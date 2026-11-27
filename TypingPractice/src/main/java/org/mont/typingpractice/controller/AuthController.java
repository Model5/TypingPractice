package org.mont.typingpractice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.mont.typingpractice.common.Result;
import org.mont.typingpractice.dto.LoginRequest;
import org.mont.typingpractice.dto.LoginResponse;
import org.mont.typingpractice.dto.RegisterDTO;
import org.mont.typingpractice.service.UserService;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "认证", description = "注册、登录、获取当前用户信息，登录/注册为公开接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private UserService userService;

    @Operation(summary = "注册", description = "创建新用户，默认角色 USER、状态正常。密码用 BCrypt 加密存储。")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterDTO dto) {
        log.info("接收到注册请求");
        return userService.register(dto);
    }

    @Operation(summary = "登录", description = "用用户名密码换取 JWT token，前端存 localStorage，后续请求带 Authorization: Bearer <token>")
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        log.info("接收到登录请求");
        return userService.login(request);
    }

    @Operation(summary = "当前用户", description = "需要 token。返回 JWT 中的用户名，用于验证 token 是否有效。")
    @SecurityRequirement(name = "Bearer")
    @GetMapping("/me")   // ← 原来写的是 "me"，少了斜杠，已补上
    public Result<String> me(
            @Parameter(hidden = true) @RequestAttribute("username") String name) {
        log.info("接收到 me 请求");
        return Result.ok("success", "当前登录用户: " + name);
    }
}