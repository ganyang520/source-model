package com.ganmou.service.mannager.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ganmou.Result;
import com.ganmou.enums.ResultCode;
import com.ganmou.mapper.EsDeviceRealTime;
import com.ganmou.mapper.RevenueRecordMapper;
import com.ganmou.pojo.DeviceRealtime;
import com.ganmou.pojo.EsRevenueRecord;
import com.ganmou.service.mannager.RevenueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.*;

@Service
@Slf4j
@Transactional(propagation = Propagation.REQUIRED)
public class RevenueServiceImpl implements RevenueService {

    @Autowired
    private RevenueRecordMapper revenueRecordMapper;

    @Autowired
    private EsDeviceRealTime esDeviceRealTime;

    /**
     * 获取收益汇总（今日、本周、本月总收益）
     * 查询es_revenue_record表，按时间范围聚合计算
     */
    @Override
    public Result<Map<String, Object>> getSummary() {
        log.info("调用收益汇总API - 获取今日、本周、本月收益汇总");

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate monthStart = today.withDayOfMonth(1);

        Date todayDate = localDateToDate(today);
        Date weekStartDate = localDateToDate(weekStart);
        Date monthStartDate = localDateToDate(monthStart);
        Date tomorrowDate = localDateToDate(today.plusDays(1));

        // 今日收益
        BigDecimal todayRevenue = sumRevenueBetween(todayDate, tomorrowDate);
        // 本周收益
        BigDecimal weekRevenue = sumRevenueBetween(weekStartDate, tomorrowDate);
        // 本月收益
        BigDecimal monthRevenue = sumRevenueBetween(monthStartDate, tomorrowDate);

        // 近7天趋势
        List<Map<String, Object>> chartData = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            Date dayStart = localDateToDate(d);
            Date dayEnd = localDateToDate(d.plusDays(1));
            BigDecimal dayRevenue = sumRevenueBetween(dayStart, dayEnd);
            Map<String, Object> point = new HashMap<>();
            point.put("label", i == 0 ? "今天" : d.toString().substring(5)); // MM-DD
            point.put("value", dayRevenue);
            chartData.add(point);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("today", todayRevenue.setScale(2, RoundingMode.HALF_UP).toString());
        data.put("week", weekRevenue.setScale(2, RoundingMode.HALF_UP).toString());
        data.put("month", monthRevenue.setScale(2, RoundingMode.HALF_UP).toString());
        data.put("chartData", chartData);

        log.info("收益汇总查询完成 - 今日: {}, 本周: {}, 本月: {}",
                data.get("today"), data.get("week"), data.get("month"));

        return Result.success(data);
    }

    /**
     * 获取收益趋势数据，支持按小时(day)、按天(week)、按周(month)三种维度
     */
    @Override
    public Result<Map<String, Object>> getTrend(String period, String deviceCode) {
        log.info("调用收益趋势API - 时间维度: {}, 设备: {}",
                period, deviceCode == null || deviceCode.isEmpty() ? "全部设备" : deviceCode);

        LocalDate today = LocalDate.now();
        List<Map<String, Object>> chartData = new ArrayList<>();

        if ("day".equals(period)) {
            // 按小时统计今日
            Date todayDate = localDateToDate(today);
            for (int h = 0; h < 24; h++) {
                Map<String, Object> point = new HashMap<>();
                point.put("label", String.valueOf(h));
                point.put("value", sumRevenueByHour(todayDate, h, deviceCode));
                chartData.add(point);
            }
        } else if ("week".equals(period)) {
            // 按天统计近7天
            for (int i = 6; i >= 0; i--) {
                LocalDate d = today.minusDays(i);
                Date dayStart = localDateToDate(d);
                Date dayEnd = localDateToDate(d.plusDays(1));
                Map<String, Object> point = new HashMap<>();
                point.put("label", d.toString().substring(5));
                point.put("value", sumRevenueBetween(dayStart, dayEnd, deviceCode));
                chartData.add(point);
            }
        } else if ("month".equals(period)) {
            // 按周统计本月
            LocalDate monthStart = today.withDayOfMonth(1);
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            // 计算本月有几周，按周分组
            Map<Integer, BigDecimal> weekRevenue = new LinkedHashMap<>();
            LocalDate cursor = monthStart;
            while (!cursor.isAfter(today)) {
                int weekNum = cursor.get(weekFields.weekOfMonth());
                Date dayStart = localDateToDate(cursor);
                Date dayEnd = localDateToDate(cursor.plusDays(1));
                BigDecimal rev = sumRevenueBetween(dayStart, dayEnd, deviceCode);
                weekRevenue.merge(weekNum, rev, BigDecimal::add);
                cursor = cursor.plusDays(1);
            }
            for (Map.Entry<Integer, BigDecimal> entry : weekRevenue.entrySet()) {
                Map<String, Object> point = new HashMap<>();
                point.put("label", "第" + entry.getKey() + "周");
                point.put("value", entry.getValue());
                chartData.add(point);
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("chartData", chartData);

        log.info("收益趋势查询完成 - 时间维度: {}, 数据点数: {}", period, chartData.size());
        return Result.success(data);
    }

    /**
     * 获取设备收益排行，按指定时间范围内的总收益降序排列
     */
    @Override
    public Result<Map<String, Object>> getRanking(String period) {
        log.info("调用设备排行API - 时间维度: {}", period);

        LocalDate today = LocalDate.now();
        Date startDate;
        if ("week".equals(period)) {
            startDate = localDateToDate(today.with(DayOfWeek.MONDAY));
        } else {
            startDate = localDateToDate(today.withDayOfMonth(1));
        }
        Date endDate = localDateToDate(today.plusDays(1));

        // 按设备聚合收益
        QueryWrapper<EsRevenueRecord> wrapper = new QueryWrapper<>();
        wrapper.select("device_code as deviceCode", "IFNULL(SUM(revenue), 0) as revenue",
                        "IFNULL(SUM(charge_kwh), 0) as chargeKwh",
                        "IFNULL(SUM(discharge_kwh), 0) as dischargeKwh")
                .ge("record_date", startDate)
                .lt("record_date", endDate)
                .groupBy("device_code")
                .orderByDesc("SUM(revenue)");

        List<Map<String, Object>> rankingList = revenueRecordMapper.selectMaps(wrapper);

        // 补充设备名称和健康度
        for (Map<String, Object> item : rankingList) {
            String deviceCode = (String) item.get("deviceCode");
            DeviceRealtime rt = esDeviceRealTime.selectOne(
                    new QueryWrapper<DeviceRealtime>().eq("device_code", deviceCode));
            item.put("deviceName", deviceCode);
            if (rt != null && rt.getHealth() != null) {
                item.put("health", rt.getHealth().intValue());
            } else {
                item.put("health", 0);
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("rankingList", rankingList);

        log.info("设备排行查询完成 - 时间维度: {}, 排行数量: {}", period, rankingList.size());
        return Result.success(data);
    }

    /**
     * 获取单设备收益明细，按小时展示
     */
    @Override
    public Result<Map<String, Object>> getDetail(String deviceCode, String date) {
        log.info("调用收益明细API - 设备: {}, 日期: {}", deviceCode, date);

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date queryDate = sdf.parse(date);
            Date nextDate = sdf.parse(date);
            Calendar cal = Calendar.getInstance();
            cal.setTime(nextDate);
            cal.add(Calendar.DAY_OF_MONTH, 1);
            nextDate = cal.getTime();

            QueryWrapper<EsRevenueRecord> wrapper = new QueryWrapper<>();
            wrapper.eq("device_code", deviceCode)
                    .ge("record_date", queryDate)
                    .lt("record_date", nextDate)
                    .orderByAsc("record_hour");

            List<EsRevenueRecord> records = revenueRecordMapper.selectList(wrapper);

            Map<String, Object> data = new HashMap<>();
            data.put("details", records);

            log.info("收益明细查询完成 - 设备: {}, 日期: {}, 记录数: {}", deviceCode, date, records.size());
            return Result.success(data);
        } catch (Exception e) {
            log.error("收益明细查询失败 - 设备: {}, 日期: {}", deviceCode, date, e);
            return Result.error(ResultCode.INTERNAL_SERVER_ERROR, "查询收益明细失败");
        }
    }

    /**
     * 计算指定时间范围内的总收益
     */
    private BigDecimal sumRevenueBetween(Date start, Date end) {
        QueryWrapper<EsRevenueRecord> wrapper = new QueryWrapper<>();
        wrapper.select("IFNULL(SUM(revenue), 0) as total")
                .ge("record_date", start)
                .lt("record_date", end);
        List<Map<String, Object>> result = revenueRecordMapper.selectMaps(wrapper);
        if (result.isEmpty() || result.get(0).get("total") == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(result.get(0).get("total").toString());
    }

    /**
     * 计算指定时间范围内指定设备的总收益
     */
    private BigDecimal sumRevenueBetween(Date start, Date end, String deviceCode) {
        QueryWrapper<EsRevenueRecord> wrapper = new QueryWrapper<>();
        wrapper.select("IFNULL(SUM(revenue), 0) as total")
                .ge("record_date", start)
                .lt("record_date", end);
        if (deviceCode != null && !deviceCode.isEmpty()) {
            wrapper.eq("device_code", deviceCode);
        }
        List<Map<String, Object>> result = revenueRecordMapper.selectMaps(wrapper);
        if (result.isEmpty() || result.get(0).get("total") == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(result.get(0).get("total").toString());
    }

    /**
     * 计算指定小时指定设备的收益
     */
    private BigDecimal sumRevenueByHour(Date date, int hour, String deviceCode) {
        QueryWrapper<EsRevenueRecord> wrapper = new QueryWrapper<>();
        wrapper.select("IFNULL(SUM(revenue), 0) as total")
                .eq("record_date", date)
                .eq("record_hour", hour);
        if (deviceCode != null && !deviceCode.isEmpty()) {
            wrapper.eq("device_code", deviceCode);
        }
        List<Map<String, Object>> result = revenueRecordMapper.selectMaps(wrapper);
        if (result.isEmpty() || result.get(0).get("total") == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(result.get(0).get("total").toString());
    }

    private Date localDateToDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
