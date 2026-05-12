package com.ganmou.util;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component

/*
* 用于存储生成的电流，电压，功率还有soc
*
* */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceData {

    private double voltage;
    private double current;
    private double power;
    private double soc;
    private double temp;

}
