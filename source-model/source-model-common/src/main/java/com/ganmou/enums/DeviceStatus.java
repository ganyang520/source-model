package com.ganmou.enums;

public enum DeviceStatus {
    RUNNING(1,"运行"),
    STOP(2,"停机"),
    WARNING(3,"告警");

    private int code;
    private String message;

    DeviceStatus(int code, String message) {
        this.code = code;
        this.message = message;
    }

    DeviceStatus() {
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
