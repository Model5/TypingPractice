package org.mont.typingpractice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.mont.typingpractice.common.Result;
import org.mont.typingpractice.dto.PublicProfileVO;
import org.mont.typingpractice.dto.UpdateNicknameDTO;
import org.mont.typingpractice.dto.UpdatePasswordDTO;
import org.mont.typingpractice.entity.SysUser;
import org.mont.typingpractice.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Slf4j
@Tag(name = "用户", description = "个人信息、头像、昵称、密码、注销、公开档案，全部需要 token")
@SecurityRequirement(name = "Bearer")
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    @Operation(summary = "获取当前用户信息", description = "返回 id、username、nickname、avatar、role、status、createTime，password 置 null 不返回")
    @GetMapping("/info")
    public Result<SysUser> info(Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        SysUser u = userService.getUserInfo(userId);
        if (u != null) {
            u.setPassword(null);
            log.info("已获取用户 {} 的信息", u.getUsername());
        }
        return Result.ok(u);
    }

    @Operation(summary = "上传头像", description = "multipart/form-data，字段名 file。支持 jpg/png/webp，上传成功后返回头像 URL")
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(
            @Parameter(description = "头像文件，字段名必须是 file") @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        log.info("用户 id={} 上传头像", userId);
        return userService.uploadAvatar(userId, file);
    }

    @Operation(summary = "修改昵称", description = "昵称不能为空")
    @PutMapping("/nickname")
    public Result<Void> updateNickname(@RequestBody UpdateNicknameDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        log.info("用户 id={} 修改昵称", userId);
        return userService.updateNickname(userId, dto.getNickname());
    }

    @Operation(summary = "修改密码", description = "需要提供原密码验证。修改成功后旧 token 仍然有效直到过期，建议前端强制退出重新登录")
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody UpdatePasswordDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        log.info("用户 id={} 修改密码", userId);
        return userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
    }

    @Operation(summary = "注销账号", description = "请求体 {\"password\": \"xxx\"}，密码校验通过后删除账号及关联的练习记录，不可恢复")
    @DeleteMapping("/account")
    public Result<Void> deleteAccount(
            @Parameter(description = "请求体 {\"password\": \"原密码\"}", example = "{\"password\": \"123456\"}")
            @RequestBody Map<String, String> body,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return userService.deleteAccount(userId, body.get("password"));
    }

    @Operation(summary = "查看公开档案", description = "查看任意用户的公开信息：头像、昵称、最佳成绩、最近记录。不含密码")
    @GetMapping("/{id}/public")
    public Result<PublicProfileVO> publicProfile(
            @Parameter(description = "目标用户 ID", example = "2") @PathVariable Long id) {
        log.info("获取用户 id={} 的公开档案", id);
        return userService.publicProfile(id);
    }
}