package com.example.common.exception;

public class NotLoginException extends BizException {
    public NotLoginException() {
        super(ErrorCode.NOT_LOGIN);
    }

    public NotLoginException(String message) {
        super(ErrorCode.NOT_LOGIN.getCode(), message);
    }
}
