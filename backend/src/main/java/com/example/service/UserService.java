package com.example.service;

import com.example.dto.*;
import com.example.vo.LoginVO;
import com.example.vo.UserVO;

public interface UserService {
    LoginVO wechatLogin(WechatLoginDTO dto);

    LoginVO login(LoginDTO dto);

    Long register(RegisterDTO dto);

    UserVO getUserInfo(Long userId);

    void updateUserInfo(Long userId, UpdateUserInfoDTO dto);

    String uploadAvatar(Long userId, byte[] file);

    void logout(Long userId);
}
