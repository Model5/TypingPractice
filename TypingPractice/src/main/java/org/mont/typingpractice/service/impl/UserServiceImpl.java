package org.mont.typingpractice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.mont.typingpractice.common.Result;
import org.mont.typingpractice.dto.LoginRequest;
import org.mont.typingpractice.dto.LoginResponse;
import org.mont.typingpractice.dto.PublicProfileVO;
import org.mont.typingpractice.dto.RegisterDTO;
import org.mont.typingpractice.entity.PracticeRecord;
import org.mont.typingpractice.entity.SysUser;
import org.mont.typingpractice.mapper.PracticeRecordMapper;
import org.mont.typingpractice.mapper.SysUserMapper;
import org.mont.typingpractice.service.UserService;
import org.mont.typingpractice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private PasswordEncoder encoder;

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private PracticeRecordMapper recordMapper;

    @Value("${file.upload-path}")
    private String uploadPath; //上传路径

    @Override
    public Result<Void> register(RegisterDTO dto) { //注册功能
        if (dto == null
                || dto.getUsername() == null || dto.getUsername().isBlank()
                || dto.getPassword() == null || dto.getPassword().isBlank())
            return Result.fail( "用户名和密码不能为空" );

        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) return Result.fail("已存在该用户");

        log.info("准备注册新账户");
        SysUser user = new SysUser(); //获取账户对象

        user.setUsername(dto.getUsername());
        log.info("设置新账号的username为{}" , dto.getUsername());

        user.setPassword(encoder.encode(dto.getPassword()));
        log.info("设置新账户的密码");

        user.setNickname(dto.getNickname());
        log.info("设置新账户的昵称是{}", dto.getNickname());

        user.setStatus(1);
        log.info("初始化新账户状态");

        userMapper.insert(user);
        log.info("新建账户");

        return Result.ok("已成功注册");
    }

    @Override
    public Result<LoginResponse> login(LoginRequest request) { //登录功能
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );

        if (user == null || !encoder.matches(request.getPassword(), user.getPassword())){
            return Result.fail("密码或用户名错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return Result.fail("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId() , user.getUsername(), user.getRole()); //获取token
        LoginResponse response = new LoginResponse(); //获取响应

        response.setUserId(user.getId());
        log.info("已设置响应用户id = {}", user.getId());

        response.setToken(token); //设置响应账户 Token
        log.info("已设置id为{}的响应账号的Token", user.getId());

        response.setNickname(user.getNickname());//设置响应账户 昵称
        log.info("已设置id为{}的响应账户的昵称为{}", user.getId() , user.getNickname());

        response.setAvatar(user.getAvatar());//设置响应账户 头像
        log.info("已设置id为{}的响应账户的头像为{}", user.getId() , user.getAvatar());

        response.setRole(user.getRole());//设置响应账户 权限
        log.info("已设置id为{}的响应用户的权限为{}", user.getId() , user.getRole());

        return Result.ok(response);
    }

    @Override
    public Result<String> uploadAvatar(Long userId, MultipartFile file) { //头像上传功能
        if (file == null || file.isEmpty()) return Result.fail("文件为空");

        String name = file.getOriginalFilename();
        String ext = name != null && name.contains(".")
                ? name.substring(name.lastIndexOf(".")).toLowerCase() : "";
        if (!List.of(".jpg", ".jpeg", ".png", ".webp", ".gif").contains(ext)) {
            return Result.fail("只支持 jpg/png/webp/gif");
        }

        try {
            String dir = uploadPath + "avatar/";
            File dirFile = new File(dir);

            if (!dirFile.exists()) if (!dirFile.mkdirs()) log.warn("创建用户上传头像文件夹错误!");

            // 先查旧头像路径（在覆盖数据库之前查）
            SysUser oldUser = userMapper.selectById(userId);
            String oldAvatar = oldUser != null ? oldUser.getAvatar() : null;

            // 保存新文件
            String filename = userId + "_" + System.currentTimeMillis() + ext;
            File newFile = new File(dir + filename);
            file.transferTo(newFile);

            // 更新数据库
            String url = "/uploads/avatar/" + filename;
            SysUser user = new SysUser();

            user.setId(userId); //设置id
            user.setAvatar(url); //设置头像

            log.info("id为{}的用户成功设置头像", userId);
            userMapper.updateById(user);

            // 新头像成功落库后，删旧文件
            deleteOldAvatar(oldAvatar);

            return Result.ok("上传成功", url);
        } catch (Exception e) {
            log.error("id为{}的用户头像上传失败, 报错消息: {}" , userId , e.getMessage());
            return Result.fail("上传失败: " + e.getMessage());
        }
    }

    private void deleteOldAvatar(String oldAvatarUrl) { //删除就头像功能
        if (oldAvatarUrl == null || oldAvatarUrl.isBlank()) return;
        if (!oldAvatarUrl.startsWith("/uploads/avatar/")) return;

        try {
            String relative = oldAvatarUrl.substring("/uploads/".length());
            File oldFile = new File(uploadPath + relative);

            String canonicalUpload = new File(uploadPath).getCanonicalPath();
            String canonicalOld = oldFile.getCanonicalPath();

            if (!canonicalOld.startsWith(canonicalUpload)) {
                log.warn("头像 跳过越界路径: {}", oldAvatarUrl);
                return;
            }

            if (oldFile.exists()) {
                boolean deleted = oldFile.delete();
                log.info("[头像] 删除旧文件 {} -> {}", oldFile.getAbsolutePath() , deleted);
            }
        } catch (Exception e) {
            log.error("头像 删除旧文件失败, 原因: {}", e.getMessage());
        }
    }

    @Override
    public Result<Void> updateNickname(Long userId, String nickname) { //更新用户昵称
        if (nickname == null || nickname.isBlank()) return Result.fail("昵称不能为空");

        SysUser u = new SysUser(); //获取用户对象

        u.setId(userId); //设置 id
        log.info("成功设置id为{}的用户的id", userId);

        u.setNickname(nickname); //设置昵称
        log.info("成功更新id为{}的用户昵称, 变为{}" , userId , nickname);

        userMapper.updateById(u);
        return Result.ok("修改成功", null);
    }

    @Override
    public Result<Void> updatePassword(Long userId, String oldPassword, String newPassword) { //更新密码
        if (newPassword == null || newPassword.length() < 6) {
            return Result.fail("新密码至少 6 位");
        }

        SysUser user = userMapper.selectById(userId); //获取用户对象

        if (user == null) return Result.fail("用户不存在");
        if (!encoder.matches(oldPassword, user.getPassword())) {
            return Result.fail("原密码错误");
        }

        SysUser u = new SysUser();

        u.setId(userId);

        u.setPassword(encoder.encode(newPassword)); //设置密码
        log.info("已更新id为{}的用户密码, 变更为{}", userId , newPassword);

        userMapper.updateById(u);

        return Result.ok("密码已修改", null);
    }

    @Override
    public Result<Void> deleteAccount(Long userId, String password) { //注销账号
        SysUser user = userMapper.selectById(userId);
        if (user == null) return Result.fail("用户不存在");
        if (!encoder.matches(password, user.getPassword())) {
            return Result.fail("密码错误，无法注销");
        }
        userMapper.deleteById(userId);
        recordMapper.delete(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getUserId, userId));
        log.info("id为{}的账号已被注销", userId);
        return Result.ok("账号已注销", null);
    }

    @Override
    public SysUser getUserInfo(Long userId) { //获取用户信息
        return userMapper.selectById(userId);
    }

    @Override
    public Result<PublicProfileVO> publicProfile(Long userId) { //查看公共档案
        SysUser user = userMapper.selectById(userId);
        if (user == null) return Result.fail("用户不存在");

        PublicProfileVO vo = new PublicProfileVO(); //获取公共档案对象

        vo.setId(userId); //设置id
        log.info("当前公共档案的id为{}", userId);

        vo.setNickname(user.getNickname()); //设置昵称
        log.info("当前公共档案(id: {})的昵称为{}", userId , user.getNickname());

        vo.setAvatar(user.getAvatar()); //设置头像
        log.info("当前公共档案(id: {})的头像为{}", userId , user.getAvatar());

        List<PracticeRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<PracticeRecord>()
                        .eq(PracticeRecord::getUserId, userId)
                        .orderByDesc(PracticeRecord::getCreateTime)
                        .last("LIMIT 10"));

        vo.setRecentRecords(records);

        vo.setTotalCount(recordMapper.selectCount(
                new LambdaQueryWrapper<PracticeRecord>()
                        .eq(PracticeRecord::getUserId, userId)));

        if (!records.isEmpty()) {
            PracticeRecord best = recordMapper.selectOne(
                    new LambdaQueryWrapper<PracticeRecord>()
                            .eq(PracticeRecord::getUserId, userId)
                            .orderByDesc(PracticeRecord::getScore)
                            .last("LIMIT 1"));
            if (best != null) {
                vo.setBestScore(best.getScore());
                vo.setBestWpm(best.getWpm());
                vo.setBestAccuracy(best.getAccuracy());
            }
        }
        return Result.ok(vo);
    }
}
