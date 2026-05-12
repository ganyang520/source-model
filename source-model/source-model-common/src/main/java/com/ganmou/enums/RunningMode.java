package com.ganmou.enums;


public enum RunningMode {
    IDLE(0, "待机"),
    CHARGING(1, "充电"),
    DISCHARGING(2, "放电"),
    STOPPED(3, "停机"); // 仅在设备停机时使用

    private int code;
    private String message;

    RunningMode() {
    }

    RunningMode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
