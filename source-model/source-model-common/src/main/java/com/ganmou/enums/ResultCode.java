package com.ganmou.enums;

import lombok.Getter;


/**
 * 响应状态码枚举
 */
@Getter
public enum ResultCode {
    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "权限不足，禁止访问"),
    NOT_FOUND(404, "资源不存在"),

    // 服务器错误
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    // 业务错误（可扩展）
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "用户名或密码错误"),
    TOKEN_INVALID(1003, "Token无效或已过期"),
    TOKEN_EXPIRED(1004, "Token已过期"),
    DEVICE_OFFLINE(2001, "设备不在线"),
    DEVICE_NOT_FOUND(2002, "设备不存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}

