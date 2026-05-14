package com.ganmou.service.alert;

import com.ganmou.Result;
import com.ganmou.dto.DeviceSearchDto;
import com.ganmou.pojo.EsAlertRecord;

import java.util.Map;

public interface EsAlertService {

    //获取当前用户所关联的设备的警告记录
    Result<Map<String,Object>> getAlertRecord(Integer userId);

    //设置已读状态
    Result<Map<String,Object>> setAlertReadStatus(Integer alertId);

    //设置已解决状态
    Result<Map<String,Object>> resolveAlert(Integer alertId);

    //手动创建告警
    Result<Map<String,Object>> createAlert(EsAlertRecord alertRecord);

    //告警页面查找设备告警信息
    Result<Map<String,Object>> searchAlertRecordByDeviceCode(DeviceSearchDto deviceSearchDto);

    //获取单条告警详情
    Result<Map<String,Object>> getAlertById(Integer alertId);
}
