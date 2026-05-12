package com.ganmou.service;

import com.ganmou.Result;
import com.ganmou.dto.DeviceSearchDto;
import com.ganmou.pojo.DeviceRealtime;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public interface EsDeviceService {
    Result<Map<String,Object>> getDeviceBaseInfo(Integer primaryUserId);

    //进行搜索时执行这个接口
    Result<Map<String,Object>> getDeviceList(DeviceSearchDto deviceSearchDto);

    //获取设备当前的信息
    Result<Map<String,Object>> getDeviceRealTime(DeviceRealtime deviceRealtime);

    //调节设备状态
    Result<Map<String,Object>> adjustDeviceStatus(DeviceRealtime deviceRealtime);


    //导出每周的报告
    void exportWeeklyReport_sheet(HttpServletResponse response, String username) throws IOException;
}
