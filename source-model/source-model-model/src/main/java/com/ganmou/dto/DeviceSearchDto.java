package com.ganmou.dto;

import com.ganmou.enums.SearchType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Component
public class DeviceSearchDto {

    private String data;
    private String type;
    private  String userName;



    public SearchType getFromType() {
        if (type.equals("deviceCode")) {
            return SearchType.DEVICE_CODE;
        } else if (type.equals("deviceName")) {
            return SearchType.DEVICE_NAME;
        } else if (type.equals("location")) {
            return SearchType.REGION;
        } else {
            return SearchType.All;
        }
    }

    @Override
    public String toString() {
        return "DeviceSearchDto{" +
                "data='" + data + '\'' +
                ", type='" + type + '\'' +
                ", userName='" + userName + '\'' +
                '}';
    }
}
