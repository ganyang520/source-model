package com.ganmou.enums;

public enum SearchType {
    DEVICE_CODE("deviceCode","设备编号"),
    DEVICE_NAME("deviceName","设备名称"),
    REGION("location","设备区域"),
    All("all","所有");


    private final String type;
    private final String message;

    SearchType(String type, String message) {
        this.type = type;
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }


    public static SearchType fromType(String type){
        for (SearchType searchType:values()){
            if(searchType.type.equals(type)){
                return searchType;
            }
        }
        return All;
    }
}
