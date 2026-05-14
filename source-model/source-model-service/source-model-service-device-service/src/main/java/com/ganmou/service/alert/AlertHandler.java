package com.ganmou.service.alert;

import com.ganmou.enums.DeviceStatus;
import com.ganmou.enums.RunningMode;
import com.ganmou.dto.Alert;
import com.ganmou.mapper.EsAlertRecordMapper;
import com.ganmou.mapper.EsDeviceRealTime;
import com.ganmou.pojo.DeviceRealtime;
import com.ganmou.pojo.EsAlertRecord;
import com.ganmou.pojo.EsDeviceInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;

@Component
@Slf4j
public class AlertHandler {

    @Autowired
    private EsAlertRecordMapper alertRecordMapper;
    @Autowired
    private EsDeviceRealTime realtimeMapper;




    public void handle(Alert alert,  EsDeviceInfo deviceInfo) {
        // 插入告警记录
        EsAlertRecord record = new EsAlertRecord();
        record.setDeviceCode(deviceInfo.getDeviceCode());
        record.setAlertType(alert.getType().name());
        record.setSeverity(alert.getSeverity());
        record.setAlertValue(BigDecimal.valueOf(alert.getValue()));
        record.setThresholdValue(BigDecimal.valueOf(alert.getThreshold()));
        record.setAlertTime(new Date());
        record.setReadedStatus(0);
        alertRecordMapper.insert(record);


    }

    //设置设备状态
    public void setDeviceStatus(Alert alert,DeviceRealtime realtime, EsDeviceInfo deviceInfo){

        //查看当前的告警等级
        log.error("设备{}的告警为{}", deviceInfo.getDeviceCode(), alert);

        // 如果是严重告警，停机
        if (alert.getSeverity().equals("CRITICAL")) {
            realtime.setStatus(DeviceStatus.STOP.getCode());
            realtime.setRunningStatus(RunningMode.STOPPED.getCode());
            // 可触发 WebSocket 推送
        }
        else if(alert.getSeverity().equals("WARNING")){
            realtime.setStatus(DeviceStatus.WARNING.getCode());
        }else{
            realtime.setStatus(DeviceStatus.RUNNING.getCode());
        }
    }

    // 告警优先级判断方法（供DigitalSimulationConfig筛选最高优先级）
    public int getSeverityPriority(String severity) {
        if ("CRITICAL".equals(severity)) {
            return 3; // 最高优先级：严重告警
        } else if ("WARNING".equals(severity)) {
            return 2; // 次高优先级：警告告警
        } else {
            return 1; // 最低优先级：信息级
        }
    }

}
