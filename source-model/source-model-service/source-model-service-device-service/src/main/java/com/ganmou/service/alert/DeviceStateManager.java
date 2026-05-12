package com.ganmou.service.alert;

import com.ganmou.enums.DeviceStatus;
import com.ganmou.enums.RunningMode;
import com.ganmou.constants.AlertConstants;
import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.util.DeviceData;
import com.ganmou.util.HealthCalculateUtil;
import org.springframework.stereotype.Component;

@Component
public class DeviceStateManager {
    //判断Runningstatus
    public RunningMode calculateRunningMode(DeviceData data, EsDeviceInfo deviceInfo, int currentDeviceStatus) {
        if (currentDeviceStatus == DeviceStatus.STOP.getCode()) {
            return RunningMode.STOPPED;
        }
        //判断是否是待机状态
        double idleThreshold = deviceInfo.getMaxPower().doubleValue() * AlertConstants.IDLE_POWER_RATIO;
        if (Math.abs(data.getPower()) < idleThreshold) {
            return RunningMode.IDLE;
        } else if (data.getPower() > 0) {
            return RunningMode.CHARGING;
        } else {
            return RunningMode.DISCHARGING;
        }
    }

    public double calculateHealth(DeviceData data, EsDeviceInfo deviceInfo) {
        //获取健康值
        Double health = HealthCalculateUtil.calculateHealth(data.getTemp(), data.getVoltage(), data.getSoc(), data.getCurrent()
                , deviceInfo.getOverCurrent(),deviceInfo.getUnderVoltage(),deviceInfo.getOverVoltage());
        return  health;
    }
}
