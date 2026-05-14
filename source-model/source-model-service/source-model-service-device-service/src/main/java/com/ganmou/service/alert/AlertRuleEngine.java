package com.ganmou.service.alert;


// 告警规则引擎
/*
*
*检测所有报警，并返回结果
*
* */

import com.ganmou.enums.RunningMode;
import com.ganmou.constants.AlertConstants;
import com.ganmou.enums.AlertType;
import com.ganmou.dto.Alert;
import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.util.DeviceData;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AlertRuleEngine {
    // 使用 ConcurrentHashMap 存储连续计数
    private Map<String, Integer> underVoltageCounter = new ConcurrentHashMap<>();
    private Map<String, Integer> overVoltageCounter = new ConcurrentHashMap<>();
    private Map<String, Integer> underCurrentCounter = new ConcurrentHashMap<>();
    private Map<String, Integer> overCurrentCounter = new ConcurrentHashMap<>();
    private Map<String, Integer> warmingTempCounter = new ConcurrentHashMap<>();
    private Map<String, Integer> overTempCounter = new ConcurrentHashMap<>();




    public List<Alert> evaluate(DeviceData data, EsDeviceInfo deviceInfo, RunningMode mode) {
        List<Alert> alerts = new ArrayList<>();



        // 欠压
        if (data.getVoltage() < deviceInfo.getUnderVoltage()) {
            int count = underVoltageCounter.getOrDefault(deviceInfo.getDeviceCode(), 0) + 1;
            alerts.add(new Alert(AlertType.UNDER_VOLTAGE, data.getVoltage(), deviceInfo.getUnderVoltage()));
            // 每次触发都会设置为告警连续触发次数达到阈值时，而达到告警次数则添加停机
            if (count >= AlertConstants.CONSECUTIVE_THRESHOLD) {
                underVoltageCounter.put(deviceInfo.getDeviceCode(), 0);
            } else {
                underVoltageCounter.put(deviceInfo.getDeviceCode(), count);
            }
        } else {
            underVoltageCounter.put(deviceInfo.getDeviceCode(), 0);
        }

        // 过压
        if (data.getVoltage() > deviceInfo.getOverVoltage()) {
            int count = overVoltageCounter.getOrDefault(deviceInfo.getDeviceCode(), 0) + 1;
            alerts.add(new Alert(AlertType.OVER_VOLTAGE, data.getVoltage(), deviceInfo.getOverVoltage()));
            if (count >= AlertConstants.CONSECUTIVE_THRESHOLD) {
                overVoltageCounter.put(deviceInfo.getDeviceCode(), 0);
                //当告警连续触发次数达到阈值时，添加欠压告警让他停止，用欠压来表示停止，实际还要在枚举上重新设置一个值让其停止
                alerts.add(new Alert(AlertType.UNDER_VOLTAGE, data.getVoltage(), deviceInfo.getOverVoltage()));
            } else {
                overVoltageCounter.put(deviceInfo.getDeviceCode(), count);
            }
        } else {
            overVoltageCounter.put(deviceInfo.getDeviceCode(), 0);
        }


        // 过流（绝对值）
        double currentAbs = Math.abs(data.getCurrent());
        if (currentAbs > deviceInfo.getOverCurrent()) {
            int count = overCurrentCounter.getOrDefault(deviceInfo.getDeviceCode(), 0) + 1;
            alerts.add(new Alert(AlertType.OVER_CURRENT, currentAbs, deviceInfo.getOverCurrent()));
            if (count >= AlertConstants.CONSECUTIVE_THRESHOLD) {
                overCurrentCounter.put(deviceInfo.getDeviceCode(), 0);
            } else {
                overCurrentCounter.put(deviceInfo.getDeviceCode(), count);
            }
        } else {
            overCurrentCounter.put(deviceInfo.getDeviceCode(), 0);
        }

        // 欠流（仅当处于充电或放电模式时检测）
        if (mode == RunningMode.CHARGING || mode == RunningMode.DISCHARGING) {
            if (currentAbs < deviceInfo.getUnderCurrent()) {
                int count = underCurrentCounter.getOrDefault(deviceInfo.getDeviceCode(), 0) + 1;
                alerts.add(new Alert(AlertType.UNDER_CURRENT, currentAbs, deviceInfo.getUnderCurrent()));
                if (count >= AlertConstants.CONSECUTIVE_THRESHOLD) {
                    underCurrentCounter.put(deviceInfo.getDeviceCode(), 0);
                    //当告警连续触发次数达到阈值时，添加过流告警让他停止，用过流来表示停止，实际还要在枚举上重新设置一个值让其停止
                    alerts.add(new Alert(AlertType.OVER_CURRENT, currentAbs, deviceInfo.getUnderCurrent()));
                } else {
                    underCurrentCounter.put(deviceInfo.getDeviceCode(), count);
                }
            } else {
                underCurrentCounter.put(deviceInfo.getDeviceCode(), 0);
            }
        }


        //告警温
        if(data.getTemp()>deviceInfo.getWarnTemp()){
            int count = warmingTempCounter.getOrDefault(deviceInfo.getDeviceCode(), 0) + 1;
            alerts.add(new Alert(AlertType.WARM_TEMP, data.getTemp(), deviceInfo.getWarnTemp()));
            if (count >= AlertConstants.CONSECUTIVE_THRESHOLD) {
                warmingTempCounter.put(deviceInfo.getDeviceCode(), 0);
            } else {
                warmingTempCounter.put(deviceInfo.getDeviceCode(), count);
            }
        } else {
            warmingTempCounter.put(deviceInfo.getDeviceCode(), 0);
        }

        //过温
        if(data.getTemp()>deviceInfo.getOverTemp()){
            int count = overTempCounter.getOrDefault(deviceInfo.getDeviceCode(), 0) + 1;
            alerts.add(new Alert(AlertType.OVER_TEMP, data.getTemp(), deviceInfo.getOverTemp()));
            if (count >= AlertConstants.CONSECUTIVE_THRESHOLD) {
                overTempCounter.put(deviceInfo.getDeviceCode(), 0);
            } else {
                overTempCounter.put(deviceInfo.getDeviceCode(), count);
            }
        } else {
            overTempCounter.put(deviceInfo.getDeviceCode(), 0);
        }



        return alerts;
    }
}
