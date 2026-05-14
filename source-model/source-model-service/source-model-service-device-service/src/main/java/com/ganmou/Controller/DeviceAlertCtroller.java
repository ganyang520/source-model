package com.ganmou.Controller;

import com.ganmou.Result;
import com.ganmou.dto.DeviceSearchDto;
import com.ganmou.pojo.EsAlertRecord;
import com.ganmou.service.alert.EsAlertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("alert")
@Slf4j
public class DeviceAlertCtroller {


    @Autowired
    private EsAlertService esAlertService;

    //对告警信息进行查询
    @GetMapping("alertsearch")
    public Result<Map<String,Object>> getAlertSearch(DeviceSearchDto deviceSearchDto){
        log.error("按{}进行查询告警信息", deviceSearchDto.getData());
        return esAlertService.searchAlertRecordByDeviceCode(deviceSearchDto);
    }

    @PutMapping("set_readed_status/{alertId}")
    public Result<Map<String,Object>> setReadedStatus(@PathVariable("alertId")Integer alertId) {
        log.info("设置告警已读，告警Id为：{}", alertId);
        return esAlertService.setAlertReadStatus(alertId);
    }

    @GetMapping("getall/{userId}")
    public Result<Map<String,Object>> getAllAlert(@PathVariable("userId") Integer userId) {
        log.info("获取告警信息，用户Id为：{}", userId);
        return esAlertService.getAlertRecord(userId);
    }

    @PutMapping("set_resolved_status/{alertId}")
    public Result<Map<String,Object>> setResolvedStatus(@PathVariable("alertId") Integer alertId) {
        log.info("设置告警已解决，告警Id为：{}", alertId);
        return esAlertService.resolveAlert(alertId);
    }

    @PostMapping("create")
    public Result<Map<String,Object>> createAlert(@RequestBody EsAlertRecord alertRecord) {
        log.info("手动创建告警 - 设备: {}, 类型: {}", alertRecord.getDeviceCode(), alertRecord.getAlertType());
        return esAlertService.createAlert(alertRecord);
    }

    @GetMapping("detail/{alertId}")
    public Result<Map<String,Object>> getAlertDetail(@PathVariable("alertId") Integer alertId) {
        log.info("获取告警详情，告警Id为：{}", alertId);
        return esAlertService.getAlertById(alertId);
    }

}
