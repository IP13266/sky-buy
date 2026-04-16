package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.exception.BizException;
import com.example.common.exception.ErrorCode;
import com.example.common.util.SensitiveUtils;
import com.example.dto.*;
import com.example.entity.LoginLogEntity;
import com.example.entity.UserEntity;
import com.example.mapper.LoginLogMapper;
import com.example.mapper.UserMapper;
import com.example.service.JwtService;
import com.example.service.UserService;
import com.example.vo.LoginVO;
import com.example.vo.UserVO;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String LOGIN_FAIL_PREFIX = "user:login:fail:";
    private static final String LOGIN_LOCK_PREFIX = "user:login:lock:";
    private static final int MAX_LOGIN_FAIL_COUNT = 5;
    private static final int LOCK_DURATION_MINUTES = 30;

    private final UserMapper userMapper;
    private final LoginLogMapper loginLogMapper;
    private final JwtService jwtService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO wechatLogin(WechatLoginDTO dto) {
        String openid = getOpenidFromWechat(dto.getCode());
        if (openid == null) {
            throw new BizException("微信登录失败，无法获取用户标识");
        }

        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getOpenid, openid);
        UserEntity user = userMapper.selectOne(wrapper);

        if (user == null) {
            user = new UserEntity();
            user.setOpenid(openid);
            user.setNickname("微信用户");
            user.setGender(0);
            user.setGrowValue(0);
            user.setMemberLevel(1);
            user.setStatus(0);
            userMapper.insert(user);
            log.info("微信登录创建新用户: openid={}", openid);
        }

        String token = jwtService.generateToken(user.getId(), openid);
        saveLoginLog(user.getId(), openid, 1, 1, null);

        return LoginVO.builder()
                .token(token)
                .userInfo(convertToUserVO(user))
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO login(LoginDTO dto) {
        String phone = dto.getPhone();
        String lockKey = LOGIN_LOCK_PREFIX + phone;

        if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
            throw new BizException(ErrorCode.ACCOUNT_LOCKED);
        }

        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getPhone, phone);
        UserEntity user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (user.getStatus() == 1) {
            throw new BizException("账号已被禁用");
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            handleLoginFail(phone);
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }

        redisTemplate.delete(LOGIN_FAIL_PREFIX + phone);

        String token = jwtService.generateToken(user.getId(), user.getOpenid());
        saveLoginLog(user.getId(), phone, 2, 1, null);

        log.info("用户登录成功: userId={}, phone={}", user.getId(), SensitiveUtils.maskPhone(phone));

        return LoginVO.builder()
                .token(token)
                .userInfo(convertToUserVO(user))
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(RegisterDTO dto) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getPhone, dto.getPhone());
        if (userMapper.selectOne(wrapper) != null) {
            throw new BizException(ErrorCode.PHONE_ALREADY_EXISTS);
        }

        if (!validateVerificationCode(dto.getPhone(), dto.getCode())) {
            throw new BizException(ErrorCode.VERIFICATION_CODE_ERROR);
        }

        UserEntity user = new UserEntity();
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname("新用户");
        user.setGender(0);
        user.setGrowValue(0);
        user.setMemberLevel(1);
        user.setStatus(0);
        userMapper.insert(user);

        log.info("用户注册成功: userId={}, phone={}", user.getId(), SensitiveUtils.maskPhone(dto.getPhone()));

        return user.getId();
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        return convertToUserVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(Long userId, UpdateUserInfoDTO dto) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }

        userMapper.updateById(user);
        log.info("更新用户信息: userId={}", userId);
    }

    @Override
    public String uploadAvatar(Long userId, byte[] file) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        String avatarUrl = uploadToMinio(userId, file);
        user.setAvatar(avatarUrl);
        userMapper.updateById(user);

        log.info("上传头像: userId={}, avatarUrl={}", userId, avatarUrl);
        return avatarUrl;
    }

    @Override
    public void logout(Long userId) {
        jwtService.removeToken(userId);
        log.info("用户退出登录: userId={}", userId);
    }

    private void handleLoginFail(String phone) {
        String failKey = LOGIN_FAIL_PREFIX + phone;
        String lockKey = LOGIN_LOCK_PREFIX + phone;

        Long failCount = redisTemplate.opsForValue().increment(failKey);
        if (failCount == 1) {
            redisTemplate.expire(failKey, LOCK_DURATION_MINUTES, TimeUnit.MINUTES);
        }

        if (failCount != null && failCount >= MAX_LOGIN_FAIL_COUNT) {
            redisTemplate.opsForValue().set(lockKey, "locked", LOCK_DURATION_MINUTES, TimeUnit.MINUTES);
            redisTemplate.delete(failKey);
            log.warn("账号被锁定: phone={}", SensitiveUtils.maskPhone(phone));
        }

        int remainCount = MAX_LOGIN_FAIL_COUNT - (failCount != null ? failCount.intValue() : 0);
        String message = "密码错误，剩余" + Math.max(remainCount, 0) + "次机会";
        throw new BizException(ErrorCode.PASSWORD_ERROR.getCode(), message);
    }

    private void saveLoginLog(Long userId, String identifier, Integer loginType, Integer status, String failReason) {
        LoginLogEntity loginLog = new LoginLogEntity();
        loginLog.setUserId(userId);
        loginLog.setPhone(identifier.length() == 11 ? identifier : null);
        loginLog.setLoginType(loginType);
        loginLog.setStatus(status);
        loginLog.setFailReason(failReason);
        loginLogMapper.insert(loginLog);
    }

    private String getOpenidFromWechat(String code) {
        return "mock_openid_" + code.hashCode();
    }

    private boolean validateVerificationCode(String phone, String code) {
        return true;
    }

    private String uploadToMinio(Long userId, byte[] file) {
        return "https://minio.example.com/takeout/avatar/" + userId + "/" + System.currentTimeMillis() + ".jpg";
    }

    private UserVO convertToUserVO(UserEntity user) {
        return UserVO.builder()
                .id(user.getId())
                .openid(user.getOpenid())
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .gender(user.getGender())
                .growValue(user.getGrowValue())
                .memberLevel(user.getMemberLevel())
                .status(user.getStatus())
                .build();
    }
}
