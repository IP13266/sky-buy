package com.example.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    VALIDATION_ERROR(4000, "参数校验失败"),
    NOT_LOGIN(4001, "未登录或登录已过期"),
    USER_NOT_FOUND(4002, "用户不存在"),
    PHONE_ALREADY_EXISTS(4003, "该手机号已注册"),
    VERIFICATION_CODE_ERROR(4004, "验证码错误或已过期"),
    PASSWORD_ERROR(4005, "密码错误"),
    ACCOUNT_LOCKED(4006, "账号已被锁定，请30分钟后再试"),
    ADDRESS_LIMIT_EXCEEDED(4007, "收货地址数量已达上限"),
    ADDRESS_NOT_FOUND(4008, "收货地址不存在"),
    ACCESS_DENIED(4003, "无权限访问"),
    RESOURCE_NOT_FOUND(4004, "资源不存在"),
    RATE_LIMIT_EXCEEDED(4029, "请求过于频繁"),
    SERVER_ERROR(5000, "服务器内部错误");

    private final Integer code;
    private final String message;
}
