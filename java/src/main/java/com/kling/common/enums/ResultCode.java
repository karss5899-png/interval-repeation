package com.kling.common.enums;

import lombok.Getter;

@Getter
public enum ResultCode {
    
    SUCCESS(0, "操作成功"),
    FAILED(10001, "系统异常"),
    VALIDATE_FAILED(10002, "参数校验失败"),
    UNAUTHORIZED(10003, "暂无权限或token已经过期"),
    FORBIDDEN(10004, "没有相关权限");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}

