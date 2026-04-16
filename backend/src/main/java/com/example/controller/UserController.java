package com.example.controller;

import com.example.common.result.Result;
import com.example.dto.*;
import com.example.interceptor.AuthInterceptor;
import com.example.service.UserService;
import com.example.vo.LoginVO;
import com.example.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户接口")
public class UserController {

    private final UserService userService;

    @PostMapping("/login/wechat")
    @Operation(summary = "微信登录")
    public Result<LoginVO> wechatLogin(@Valid @RequestBody WechatLoginDTO dto) {
        return Result.success(userService.wechatLogin(dto));
    }

    @PostMapping("/login")
    @Operation(summary = "账号密码登录")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Long> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success(userService.register(dto));
    }

    @GetMapping("/info")
    @Operation(summary = "获取用户信息")
    public Result<UserVO> getUserInfo() {
        Long userId = AuthInterceptor.getUserId();
        return Result.success(userService.getUserInfo(userId));
    }

    @PutMapping("/info")
    @Operation(summary = "更新用户信息")
    public Result<Void> updateUserInfo(@Valid @RequestBody UpdateUserInfoDTO dto) {
        Long userId = AuthInterceptor.getUserId();
        userService.updateUserInfo(userId, dto);
        return Result.success();
    }

    @PostMapping("/avatar")
    @Operation(summary = "上传头像")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = AuthInterceptor.getUserId();
        try {
            String avatarUrl = userService.uploadAvatar(userId, file.getBytes());
            return Result.success(avatarUrl);
        } catch (Exception e) {
            log.error("上传头像失败", e);
            return Result.error("上传头像失败");
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录")
    public Result<Void> logout() {
        Long userId = AuthInterceptor.getUserId();
        userService.logout(userId);
        return Result.success();
    }
}
