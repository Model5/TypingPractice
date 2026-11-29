package org.mont.typingpractice.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.mont.typingpractice.annotation.RequireRole;
import org.mont.typingpractice.common.Result;
import org.mont.typingpractice.dto.AdminUpdateUserDTO;
import org.mont.typingpractice.dto.AdminUserVO;
import org.mont.typingpractice.entity.SysUser;
import org.mont.typingpractice.mapper.SysUserMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@Tag(name = "后台" , description = "管理员控制器, 可查看或修改用户信息")
@RequestMapping("/api/admin")
@PreAuthorize("ADMIN")
public class AdminController { //管理员控制器

    @Resource
    private SysUserMapper userMapper;

    @Operation(
            summary = "查询用户列表",
            description = "返回所有用户，可按用户名或昵称模糊搜索。响应不含密码。"
    )
    @GetMapping("/users")
    public Result<List<AdminUserVO>> listUsers(
            @Parameter(description = "搜索关键词，匹配用户名或昵称，可不传", example = "test")
            @RequestParam(required = false) String keyword) {

        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.like(SysUser::getUsername, keyword).or().like(SysUser::getNickname, keyword);
        }
        qw.orderByAsc(SysUser::getId);

        List<AdminUserVO> list = userMapper.selectList(qw).stream().map(u -> {
            AdminUserVO vo = new AdminUserVO();
            vo.setId(u.getId());
            vo.setUsername(u.getUsername());
            vo.setNickname(u.getNickname());
            vo.setAvatar(u.getAvatar());
            vo.setRole(u.getRole());
            vo.setStatus(u.getStatus());
            vo.setCreateTime(u.getCreateTime());
            return vo;
        }).collect(Collectors.toList());

        return Result.ok(list);
    }

    @Operation(
            summary = "修改用户信息",
            description = "可修改昵称和角色。角色只允许 USER 或 ADMIN，传 null 表示不修改。"
    )

    @PutMapping("/user/{id}")
    public Result<Void> updateUser(
            @Parameter(description = "目标用户 ID", example = "2") @PathVariable Long id,
            @RequestBody AdminUpdateUserDTO dto) {

        if (dto.getRole() != null && !List.of("USER", "ADMIN").contains(dto.getRole())) {
            return Result.fail("角色只能是 USER 或 ADMIN");
        }

        SysUser u = new SysUser();
        u.setId(id);
        log.info("准备更新用户 id={}", id);

        u.setNickname(dto.getNickname());
        log.info("设置昵称为: {}", dto.getNickname());

        u.setRole(dto.getRole());
        log.info("设置角色为: {}", dto.getRole());

        userMapper.updateById(u);
        log.info("已更新用户 id={} 信息", id);

        return Result.ok("已更新", null);
    }

    @Operation(
            summary = "封禁 / 解封用户",
            description = "status=0 封禁，status=1 解封。不能封禁自己。"
    )
    @PutMapping("/user/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "目标用户 ID", example = "2") @PathVariable Long id,
            @Parameter(description = "请求体 {\"status\": 0}，0 封禁、1 解封", example = "{\"status\": 0}")
            @RequestBody java.util.Map<String, Integer> body,
            HttpServletRequest request) {

        Integer status = body.get("status");
        if (status == null || (status != 0 && status != 1)) {
            return Result.fail("status 只能是 0 或 1");
        }

        Long currentId = (Long) request.getAttribute("userId");
        if (id.equals(currentId)) {
            return Result.fail("不能封禁自己");
        }

        SysUser u = new SysUser();
        u.setId(id);
        u.setStatus(status);
        userMapper.updateById(u);

        log.info("已将用户 id={} {}", id, status == 1 ? "解封" : "封禁");
        return Result.ok(status == 1 ? "已解封" : "已封禁", null);
    }
}