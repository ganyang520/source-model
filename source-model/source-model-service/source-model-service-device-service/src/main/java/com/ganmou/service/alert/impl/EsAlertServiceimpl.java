package com.ganmou.service.alert.impl;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ganmou.Result;
import com.ganmou.dto.DeviceSearchDto;
import com.ganmou.enums.ResultCode;
import com.ganmou.enums.SearchType;
import com.ganmou.mapper.EsAlertRecordMapper;
import com.ganmou.mapper.EsDeviceRealTime;
import com.ganmou.pojo.DeviceRealtime;
import com.ganmou.pojo.EsAlertRecord;
import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.service.alert.EsAlertService;
import com.ganmou.strage.DeviceSearchStrage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

@Service
@Slf4j
@Transactional(propagation = Propagation.REQUIRED)
public class EsAlertServiceimpl implements EsAlertService {
    @Autowired
    private EsAlertRecordMapper esAlertRecordMapper;

    @Autowired
    private EsDeviceRealTime esDeviceRealTime;


    @Autowired
    private List<DeviceSearchStrage> strategies;

    @Override
    public Result<Map<String, Object>> getAlertRecord(Integer userId) {
        log.info("获取用户{}所管理的设备的告警记录", userId);
        List<EsAlertRecord> allAlertRecord = esAlertRecordMapper.getAllAlertRecord(userId);
        if (allAlertRecord != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("alertRecords", allAlertRecord);
            return Result.success(data);
        } else {
            return Result.error(400, "当前没有告警");
        }
    }

    @Override
    public Result<Map<String, Object>> setAlertReadStatus(Integer alertId) {
        log.info("设置告警{}已读", alertId);

        LambdaQueryWrapper<EsAlertRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EsAlertRecord::getId, alertId);
        EsAlertRecord esAlertRecord = esAlertRecordMapper.selectOne(queryWrapper);
        esAlertRecord.setReadedStatus(1);

        int status = esAlertRecordMapper.update(esAlertRecord, queryWrapper);
        try {
            if(status>0){
                recoverDeviceIfAllClear(esAlertRecord.getDeviceCode());
                Map<String,Object> data = new HashMap<>();
                return Result.success(data);
            }else{
                log.error("告警已读标记失败：无匹配数据");
                return Result.error(400,"标记已读失败，未找到对应告警");
            }
        } catch (Exception e) {
            log.error("告警已读标记异常：", e);
            return Result.error(403,"系统异常，标记已读失败");
        }

    }

    @Override
    public Result<Map<String, Object>> resolveAlert(Integer alertId) {
        log.info("设置告警{}已解决", alertId);

        LambdaQueryWrapper<EsAlertRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EsAlertRecord::getId, alertId);
        EsAlertRecord esAlertRecord = esAlertRecordMapper.selectOne(queryWrapper);
        if (esAlertRecord == null) {
            return Result.error(400, "未找到对应告警");
        }
        esAlertRecord.setReadedStatus(2);

        int status = esAlertRecordMapper.update(esAlertRecord, queryWrapper);
        if (status > 0) {
            recoverDeviceIfAllClear(esAlertRecord.getDeviceCode());
            Map<String, Object> data = new HashMap<>();
            return Result.success(data);
        } else {
            log.error("告警解决标记失败：无匹配数据");
            return Result.error(400, "标记已解决失败，未找到对应告警");
        }
    }

    @Override
    public Result<Map<String, Object>> createAlert(EsAlertRecord alertRecord) {
        log.info("手动创建告警 - 设备: {}, 类型: {}, 级别: {}",
                alertRecord.getDeviceCode(), alertRecord.getAlertType(), alertRecord.getSeverity());

        alertRecord.setCreatedAt(new Date());
        if (alertRecord.getAlertTime() == null) {
            alertRecord.setAlertTime(new Date());
        }
        if (alertRecord.getReadedStatus() == null) {
            alertRecord.setReadedStatus(0);
        }

        int inserted = esAlertRecordMapper.insert(alertRecord);
        if (inserted > 0) {
            // 根据告警级别更新设备状态
            updateDeviceStatus(alertRecord.getDeviceCode(), alertRecord.getSeverity());

            Map<String, Object> data = new HashMap<>();
            data.put("alertId", alertRecord.getId());
            return Result.success(data);
        } else {
            return Result.error(500, "创建告警失败");
        }
    }

    /**
     * 根据告警级别更新设备状态
     * CRITICAL → 停机(2), WARNING → 告警(3), INFO → 运行(1)
     */
    private void updateDeviceStatus(String deviceCode, String severity) {
        try {
            DeviceRealtime realtime = esDeviceRealTime.selectOne(
                    new LambdaQueryWrapper<DeviceRealtime>().eq(DeviceRealtime::getDeviceCode, deviceCode));
            if (realtime != null) {
                int newStatus;
                if ("CRITICAL".equals(severity) || "WARNING".equals(severity)) {
                    newStatus = 3; // 告警
                } else {
                    newStatus = 1; // 运行
                }
                if (newStatus > realtime.getStatus()) {
                    realtime.setStatus(newStatus);
                    esDeviceRealTime.update(realtime,
                            new LambdaQueryWrapper<DeviceRealtime>().eq(DeviceRealtime::getDeviceCode, deviceCode));
                    log.info("手动告警触发设备状态变更 - 设备: {}, 新状态: {}", deviceCode, newStatus);
                }
            }
        } catch (Exception e) {
            log.error("更新设备状态失败 - deviceCode: {}", deviceCode, e);
        }
    }


    /**
     * 告警确认/解决后，检查该设备是否还有待处理告警，没有则恢复为正常运行
     */
    private void recoverDeviceIfAllClear(String deviceCode) {
        try {
            Integer pending = esAlertRecordMapper.selectCount(
                    new LambdaQueryWrapper<EsAlertRecord>()
                            .eq(EsAlertRecord::getDeviceCode, deviceCode)
                            .eq(EsAlertRecord::getReadedStatus, 0));
            if (pending == 0) {
                DeviceRealtime realtime = esDeviceRealTime.selectOne(
                        new LambdaQueryWrapper<DeviceRealtime>().eq(DeviceRealtime::getDeviceCode, deviceCode));
                if (realtime != null && realtime.getStatus() != 1) {
                    realtime.setStatus(1);
                    esDeviceRealTime.update(realtime,
                            new LambdaQueryWrapper<DeviceRealtime>().eq(DeviceRealtime::getDeviceCode, deviceCode));
                    log.info("设备{}告警已全部处理，恢复为正常运行", deviceCode);
                }
            }
        } catch (Exception e) {
            log.error("恢复设备状态失败 - deviceCode: {}", deviceCode, e);
        }
    }

    @Override
    public Result<Map<String, Object>> getAlertById(Integer alertId) {
        log.info("获取告警详情，告警Id为：{}", alertId);
        EsAlertRecord record = esAlertRecordMapper.selectById(alertId);
        if (record == null) {
            return Result.error(ResultCode.NOT_FOUND, "告警不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("alertInfo", record);
        return Result.success(data);
    }

    //告警页的告警设备查询
    public Result<Map<String,Object>> searchAlertRecordByDeviceCode(DeviceSearchDto deviceSearchDto){

        if (deviceSearchDto.getUserName() == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }


        //获取搜索属性
        SearchType searchType = deviceSearchDto.getFromType();
        //获取搜索内容
        String Value = deviceSearchDto.getData();


        LambdaQueryWrapper<EsAlertRecord> wrapper = new LambdaQueryWrapper<>();

        //获取要查询的条件
        //封装wrapper

        if (Value != null) {

            for (DeviceSearchStrage deviceSearchStrage : strategies) {

                if (deviceSearchStrage.surpport(searchType)) {
                    deviceSearchStrage.builAlertQuery(wrapper,
                            deviceSearchDto.getData(), deviceSearchDto.getUserName());
                  log.info("searchtype" + searchType);
                    break;
                }
            }
        }


        List<EsAlertRecord> result = esAlertRecordMapper.selectList(wrapper);

        Map<String, Object> data = new HashMap<>();

        if (!result.isEmpty()) {
            data.put("alertdeviceList", result);
            return Result.success(data);
        } else {
            return Result.error(ResultCode.DEVICE_NOT_FOUND);
        }

    }
}
