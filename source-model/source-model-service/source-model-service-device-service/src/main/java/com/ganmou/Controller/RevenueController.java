package com.ganmou.Controller;

import com.ganmou.AppJwtUtil;
import com.ganmou.Result;
import com.ganmou.service.mannager.RevenueService;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/revenue")
@Slf4j
public class RevenueController {

    @Autowired
    private RevenueService revenueService;

    @Autowired
    private AppJwtUtil jwtUtil;

    /**
     * 收益汇总API
     * 功能：获取今日收益、本周收益、本月收益以及近7天趋势数据
     * 调用方：商业运营首页(mgr/home)
     */
    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary() {
        log.info("调用[/revenue/summary]收益汇总接口 - 查询今日、本周、本月收益及近7天趋势");
        Result<Map<String, Object>> result = revenueService.getSummary();
        log.info("[/revenue/summary]收益汇总接口执行完成 - 状态码: {}", result.getCode());
        return result;
    }

    /**
     * 收益趋势API
     * 功能：按指定时间维度(day按小时/week按天/month按周)和可选设备查询收益趋势数据
     * 调用方：商业运营收益报表页(mgr/revenue) - 趋势图表
     */
    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrend(
            @RequestParam(defaultValue = "day") String period,
            @RequestParam(required = false) String deviceCode) {
        log.info("调用[/revenue/trend]收益趋势接口 - 时间维度: {}, 设备: {}",
                period, deviceCode == null || deviceCode.isEmpty() ? "全部设备" : deviceCode);
        Result<Map<String, Object>> result = revenueService.getTrend(period, deviceCode);
        log.info("[/revenue/trend]收益趋势接口执行完成 - 状态码: {}", result.getCode());
        return result;
    }

    /**
     * 设备收益排行API
     * 功能：按指定时间维度(week本周/month本月)查询各设备收益排行，含设备健康度
     * 调用方：商业运营设备排行页(mgr/ranking)
     */
    @GetMapping("/ranking")
    public Result<Map<String, Object>> getRanking(@RequestParam(defaultValue = "week") String period) {
        log.info("调用[/revenue/ranking]设备排行接口 - 时间维度: {}", period);
        Result<Map<String, Object>> result = revenueService.getRanking(period);
        log.info("[/revenue/ranking]设备排行接口执行完成 - 排行数量: {}, 状态码: {}",
                result.getData() != null ? ((Map) result.getData()).get("rankingList") : "null",
                result.getCode());
        return result;
    }

    /**
     * 设备收益明细API
     * 功能：查询指定设备在指定日期的逐小时收益明细（含充电量、放电量、电价）
     * 调用方：商业运营收益报表页(mgr/revenue) - 设备明细列表
     */
    @GetMapping("/detail")
    public Result<Map<String, Object>> getDetail(
            @RequestParam String deviceCode,
            @RequestParam String date) {
        log.info("调用[/revenue/detail]收益明细接口 - 设备: {}, 日期: {}", deviceCode, date);
        Result<Map<String, Object>> result = revenueService.getDetail(deviceCode, date);
        log.info("[/revenue/detail]收益明细接口执行完成 - 状态码: {}", result.getCode());
        return result;
    }

    /**
     * 收益报表导出API
     * 功能：导出指定日期范围的收益分析Excel报表（含收益汇总、设备排行、收益明细三个Sheet）
     * 调用方：商业运营报表导出页(mgr/report/export)
     */
    @GetMapping("/report")
    public void exportReport(
            HttpServletResponse response,
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam String token) throws IOException {
        Claims claimsBody = jwtUtil.getClaimsBody(token);
        if (claimsBody == null) {
            throw new RuntimeException("token已过期，请重新登录后重试");
        }
        log.info("调用[/revenue/report]收益报表导出接口 - 日期范围: {} 至 {}, userId: {}", startDate, endDate, claimsBody.get("userId"));
        revenueService.exportRevenueReport(response, startDate, endDate);
        log.info("[/revenue/report]收益报表导出完成");
    }
}
