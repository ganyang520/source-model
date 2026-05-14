package com.ganmou.service.device.impl;


import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ganmou.Result;
import com.ganmou.enums.ResultCode;
import com.ganmou.enums.SearchType;
import com.ganmou.dto.DeviceSearchDto;
import com.ganmou.mapper.EsDeviceMapper;
import com.ganmou.mapper.EsDeviceRealTime;
import com.ganmou.pojo.DeviceRealtime;
import com.ganmou.pojo.EsAlertRecord;
import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.service.EsDeviceService;
import com.ganmou.strage.DeviceSearchStrage;
import com.ganmou.vo.AlertSummaryVO;
import com.ganmou.vo.AlertTypeDistributionVO;
import com.ganmou.vo.DeviceReportVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
@Transactional("")
public class EsDeviceServiceImpl implements EsDeviceService {


    @Autowired
    private EsDeviceMapper esDeviceMapper;

    @Autowired
    private EsDeviceRealTime esDeviceRealTimeMapper;




    @Autowired
    private List<DeviceSearchStrage> strategies;


    //获取当前用户关联的设备的基础信息
    @Override
    public Result<Map<String, Object>> getDeviceBaseInfo(Integer primaryUserId) {
        List<EsDeviceInfo> result = esDeviceMapper.selectList(new LambdaQueryWrapper<EsDeviceInfo>()
                .eq(EsDeviceInfo::getPrimaryUserId, primaryUserId)
        );
        if (result != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("deviceList", result);
            return Result.success(data);
        } else {
            return Result.error(ResultCode.DEVICE_NOT_FOUND);
        }
    }


    //获取搜索后的设备的信息
    @Override
    public Result<Map<String, Object>> getDeviceList(DeviceSearchDto deviceSearchDto) {

        if (deviceSearchDto.getUserName() == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }


        //获取搜索属性
        SearchType searchType = deviceSearchDto.getFromType();
        //获取搜索内容
        String Value = deviceSearchDto.getData();


        LambdaQueryWrapper<EsDeviceInfo> wrapper = new LambdaQueryWrapper<>();

        //获取要查询的条件
        //封装wrapper

        if (Value != null) {

            for (DeviceSearchStrage deviceSearchStrage : strategies) {

                if (deviceSearchStrage.surpport(searchType)) {
                    deviceSearchStrage.buildQuery(wrapper,
                            deviceSearchDto.getData(), deviceSearchDto.getUserName());
                    System.err.println("searchtype" + searchType);
                    break;
                }
            }
        }


        List<EsDeviceInfo> result = esDeviceMapper.selectList(wrapper);

        Map<String, Object> data = new HashMap<>();

        if (!result.isEmpty()) {
            data.put("deviceList", result);
            return Result.success(data);
        } else {
            return Result.error(ResultCode.DEVICE_NOT_FOUND);
        }

    }

    //获取当前设备的实时信息
    @Override
    public Result<Map<String, Object>> getDeviceRealTime(DeviceRealtime deviceRealtime) {
        if (deviceRealtime.getDeviceCode() != null) {
            DeviceRealtime deviceRealtimeResult = esDeviceRealTimeMapper.selectOne(new LambdaQueryWrapper<DeviceRealtime>()
                    .eq(DeviceRealtime::getDeviceCode, deviceRealtime.getDeviceCode())
            );

            //判断当前设备是否有这个设备
            if (deviceRealtimeResult != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("deviceRealTime", deviceRealtimeResult);
                return Result.success(data);
            } else {
                return Result.error(ResultCode.DEVICE_NOT_FOUND);
            }
        } else {
            return Result.error(ResultCode.NOT_FOUND);
        }

    }


    //更新设备状态
    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public Result<Map<String, Object>> adjustDeviceStatus(DeviceRealtime deviceRealtime) {
        if (deviceRealtime != null) {
            // runningStatus 影响设备 status: 停机→status=2, 其他→status=1
            Integer rs = deviceRealtime.getRunningStatus();
            if (rs != null) {
                if (rs == 3) {
                    deviceRealtime.setStatus(2); // 停机
                } else {
                    deviceRealtime.setStatus(1); // 运行
                }
            }
            LambdaUpdateWrapper<DeviceRealtime> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(DeviceRealtime::getDeviceCode, deviceRealtime.getDeviceCode());
            int result = esDeviceRealTimeMapper.update(deviceRealtime, wrapper);

            if (result > 0) {
                return getDeviceRealTime(deviceRealtime);
            } else {
                return Result.error(ResultCode.BAD_REQUEST);
            }
        } else {
            return Result.error(ResultCode.NOT_FOUND);
        }
    }

    @Override
    public void exportWeeklyReport_sheet(HttpServletResponse  response,String username) throws IOException {
        AlertSummaryVO alertSummaryVO = esDeviceMapper.getAlertSummary(username);
        List<AlertSummaryVO> alertSummaryVOList = new ArrayList<>() ;
        alertSummaryVOList.add(alertSummaryVO);
        List<AlertTypeDistributionVO> alertTypeDistributionVO = esDeviceMapper.getAlertTypeDistribution(username);
        ExcelWriter writer = new ExcelWriter();
        List<DeviceReportVO> deviceReportVO = esDeviceMapper.getDeviceReport(username);
        // ========== Sheet1: 告警统计 ==========
        writer.setSheet("告警统计");

        // 写入告警汇总（单行数据）
        writer.addHeaderAlias("totalAlerts", "总告警次数");
        writer.addHeaderAlias("criticalCount", "严重告警数");
        writer.addHeaderAlias("warningCount", "一般告警数");
        writer.addHeaderAlias("resolvedCriticalCount", "已处理严重告警数");
        writer.addHeaderAlias("unresolvedCriticalCount", "未处理严重告警数");
        writer.write(alertSummaryVOList, true);

        // 空两行
        writer.passCurrentRow();
        writer.passCurrentRow();

        // 写入告警类型分布
        writer.addHeaderAlias("alertType", "告警类型");
        writer.addHeaderAlias("count", "次数");
        writer.addHeaderAlias("percentage", "占比(%)");
        writer.write(alertTypeDistributionVO, true);

        // ========== Sheet2: 设备明细 ==========
        writer.setSheet("设备明细");
        writer.addHeaderAlias("deviceCode", "设备编码");
        writer.addHeaderAlias("deviceName", "设备名称");
        writer.addHeaderAlias("region", "设备所在区域");
        writer.addHeaderAlias("running_status", "当前状态");
        writer.addHeaderAlias("health", "健康度");
        writer.addHeaderAlias("lastAlertTime", "最后告警时间");
        writer.addHeaderAlias("underVoltage_TotalAlertCount", "欠压累计告警次数");
        writer.addHeaderAlias("overVoltage_TotalAlertCount", "过压累计告警次数");
        writer.addHeaderAlias("underCurrent_TotalAlertCount", "欠流累计告警次数");
        writer.addHeaderAlias("overCurrent_TotalAlertCount", "过流累计告警次数");
        writer.addHeaderAlias("remark", "处理信息");
        writer.write(deviceReportVO, true);

        // 自动调整列宽
        writer.autoSizeColumnAll();

        // 先写入内存
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        writer.flush(baos);
        writer.close();
        byte[] excelBytes = baos.toByteArray();

        // 保存到服务器本地 Downloads 目录
        String dateStr = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        Path downloadPath = Paths.get("C:/Users/Administrator/Downloads", "DeviceAlert_report_" + dateStr + ".xlsx");
        try {
            Files.createDirectories(downloadPath.getParent());
            Files.write(downloadPath, excelBytes);
            log.info("设备报表已保存到: {}", downloadPath);
        } catch (IOException e) {
            log.error("保存设备报表到本地失败: {}", downloadPath, e);
        }

        // 输出到响应
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=DeviceAlert_report.xlsx");
        response.getOutputStream().write(excelBytes);

    }


}
