package com.kling.common.pojo;

import com.kling.common.enums.ResultCode;
import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;
    private boolean success;

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(ResultCode.SUCCESS.getCode());
        r.setMsg(ResultCode.SUCCESS.getMessage());
        r.setData(data);
        r.setSuccess(true);
        return r;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(ResultCode resultCode) {
        Result<T> r = new Result<>();
        r.setCode(resultCode.getCode());
        r.setMsg(resultCode.getMessage());
        r.setSuccess(false);
        return r;
    }

    public static <T> Result<T> error(ResultCode resultCode, String msg) {
        Result<T> r = new Result<>();
        r.setCode(resultCode.getCode());
        r.setMsg(msg);
        r.setSuccess(false);
        return r;
    }

    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMsg(msg);
        r.setSuccess(false);
        return r;
    }

    public static <T> Result<T> error(String msg) {
        return error(ResultCode.FAILED.getCode(), msg);
    }
}

