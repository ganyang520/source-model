package com.ganmou.service.alert;


import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.util.DeviceData;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;


/*
 *
 *负责生成模拟数据，充放电方向由上游DigitalSimulationConfig的滞回逻辑控制
 * */
@Component

public class DeviceDataSimulator {

    //设置一系列固定的设置为告警状态的设备
    private final static List<String> SETWARMING= Arrays.asList(
            "ESS-001","ESS-002","ESS-003","ESS-004","ESS-025","ESS-027",
            "ESS-005","ESS-006","ESS-029"
    );


    //设置告警开关，创建告警情况
    private String forceFault = null;

    /*
     * 正常故障开启时间
     * */
    private long faultStartTime = 0;
    /*
     * 持续时间
     * */
    private int faultDurationSeconds = 30;


    public void startWarming(String forceFault, int faultDurationSeconds) {
        this.forceFault = forceFault;
        this.faultStartTime = System.currentTimeMillis();
        this.faultDurationSeconds = faultDurationSeconds;
    }

    /**
     * 生成模拟设备数据
     * @param info 设备静态信息
     * @param direction 充放电方向: 1=充电, -1=放电, 0=随机
     * @param currentSoc 当前SOC百分比(0-100)，用于累进计算下一周期SOC
     */
    public DeviceData dataSimulator(EsDeviceInfo info, int direction, double currentSoc) {
        Double minVoltage = info.getUnderVoltage();
        Double maxVoltage = info.getOverVoltage();
        Double minCurrent = info.getUnderCurrent();
        Double maxCurrent = info.getOverCurrent();

        // 1. SOC 跟随方向累积变化（每30秒变化2%~5%），加入微量随机噪声
        double socChange;
        if (direction > 0) {
            socChange = 2.0 + Math.random() * 3.0;
        } else if (direction < 0) {
            socChange = -(2.0 + Math.random() * 3.0);
        } else {
            socChange = (Math.random() - 0.5) * 2.0;
        }
        double newSoc = Math.max(15.0, Math.min(95.0, currentSoc + socChange));
        double soc = newSoc / 100.0;

        // 2. 根据 SOC 计算电压（线性插值，简化模型）
        double voltage = minVoltage + (maxVoltage - minVoltage) * soc;
        voltage += (Math.random() - 0.5) * 0.5;

        // 3. 模拟电流：充电为正，放电为负
        double currentAbs = minCurrent + Math.random() * (maxCurrent - minCurrent);
        double dir = direction != 0 ? direction : (Math.random() > 0.5 ? 1.0 : -1.0);
        double current = dir * currentAbs;

        // 4. 模拟温度：与电流大小正相关
        double baseTemp = 25.0;
        double tempRise = Math.abs(current) / maxCurrent * 15.0;
        double temp = baseTemp + tempRise + (Math.random() - 0.5) * 2.0;

        // 5. 功率（kW） = 电压(V) * 电流(A) / 1000
        double power = voltage * current / 1000.0;

        //开启告警
        if (forceFault != null && (System.currentTimeMillis() - faultStartTime)
                < faultDurationSeconds * 1000L) {
            for (String s : SETWARMING) {
                if (info.getDeviceCode().equals(s)){
                    switch (forceFault) {
                        case "UNDER_VOLTAGE":
                            voltage = info.getUnderVoltage() - 5;
                            break;
                        case "OVER_VOLTAGE":
                            voltage = info.getOverVoltage() + 5;
                            break;
                        case "UNDER_CURRENT":
                            current = info.getUnderCurrent() - 5;
                            break;
                        case "OVER_CURRENT":
                            current = info.getOverCurrent()+ 5;
                            break;
                    }
                }

            }

        }
        else{
            forceFault=null;
        }

        return new DeviceData(voltage, current, power, soc, temp);
    }
}
