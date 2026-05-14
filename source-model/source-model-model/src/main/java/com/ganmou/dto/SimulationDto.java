package com.ganmou.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SimulationDto {
    // ========================
    // 设备唯一标识（必须）
    // ========================
    private Long id;

    // ========================
    // 【额定信息】从数据库查出来
    // ========================
    private Double ratedVoltage;  // 额定电压
    private Double ratedCurrent;  // 额定电流
    private Double ratedPower;    // 额定功率

    // ========================
    // 【实时信息】要模拟生成 & 更新到数据库
    // ========================
    private Integer status;       // 运行状态 1=运行
    private Double realVoltage;   // 实时电压
    private Double realCurrent;   // 实时电流
    private Double temperature;   // 温度

}
