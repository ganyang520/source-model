package com.ganmou.service.mannager;

import com.ganmou.Result;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public interface RevenueService {
    /**
     * 获取收益汇总（今日、本周、本月）
     * @return 包含today、week、month收益数据的Map
     */
    Result<Map<String, Object>> getSummary();

    /**
     * 获取收益趋势数据
     * @param period 时间维度: day(按小时)、week(按天)、month(按周)
     * @param deviceCode 设备编号，null表示全部设备
     * @return 趋势图表数据
     */
    Result<Map<String, Object>> getTrend(String period, String deviceCode);

    /**
     * 获取设备收益排行
     * @param period 时间维度: week(本周)、month(本月)
     * @return 按收益降序排列的设备列表
     */
    Result<Map<String, Object>> getRanking(String period);

    /**
     * 获取设备收益明细
     * @param deviceCode 设备编号
     * @param date 查询日期(yyyy-MM-dd)
     * @return 该设备当日的逐小时收益明细
     */
    Result<Map<String, Object>> getDetail(String deviceCode, String date);

    /**
     * 导出收益分析报表（Excel）
     * @param response HTTP响应
     * @param startDate 开始日期 yyyy-MM-dd
     * @param endDate 结束日期 yyyy-MM-dd
     */
    void exportRevenueReport(HttpServletResponse response, String startDate, String endDate) throws IOException;
}
