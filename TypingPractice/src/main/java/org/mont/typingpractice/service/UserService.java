package org.mont.typingpractice.service;

import org.mont.typingpractice.common.Result;
import org.mont.typingpractice.dto.LoginRequest;
import org.mont.typingpractice.dto.LoginResponse;
import org.mont.typingpractice.dto.PublicProfileVO;
import org.mont.typingpractice.dto.RegisterDTO;
import org.mont.typingpractice.entity.SysUser;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    Result<Void> register(RegisterDTO dto);
    Result<LoginResponse> login(LoginRequest request);
    Result<String> uploadAvatar(Long userId, MultipartFile file);
    Result<Void> updateNickname(Long userId, String nickname);
    Result<Void> updatePassword(Long userId, String oldPassword, String newPassword);
    Result<Void> deleteAccount(Long userId, String password);
    SysUser getUserInfo(Long userId);
    Result<PublicProfileVO> publicProfile(Long userId);
}
