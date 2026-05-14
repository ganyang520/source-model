package com.ganmou;

import com.ganmou.enums.ResultCode;
import lombok.Data;
import java.io.Serializable;

/**
 * 统一API响应结果封装
 */
@Data
public class Result<T> implements Serializable {
    // 状态码
    private Integer code;
    // 消息
    private String message;
    // 数据
    private T data;
    // 时间戳
    private Long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    // 成功 - 带数据
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMessage(ResultCode.SUCCESS.getMessage());
        result.setData(data);
        return result;
    }

    // 成功 - 不带数据
    public static <T> Result<T> success() {
        return success(null);
    }

    // 成功 - 自定义消息
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    // 失败 - 错误码和消息
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(null);
        return result;
    }

    // 失败 - 使用预定义的错误码
    public static <T> Result<T> error(ResultCode resultCode) {
        return error(resultCode.getCode(), resultCode.getMessage());
    }

    // 失败 - 使用预定义的错误码，自定义消息
    public static <T> Result<T> error(ResultCode resultCode, String message) {
        return error(resultCode.getCode(), message);
    }

    // 快速判断是否成功
    public boolean isSuccess() {
        return ResultCode.SUCCESS.getCode().equals(this.code);
    }
}
