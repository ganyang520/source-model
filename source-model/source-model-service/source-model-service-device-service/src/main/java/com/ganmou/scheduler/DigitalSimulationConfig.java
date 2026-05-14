package com.ganmou.scheduler;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ganmou.enums.DeviceStatus;
import com.ganmou.enums.RunningMode;
import com.ganmou.dto.Alert;
import com.ganmou.mapper.ChargeStrategyMapper;
import com.ganmou.mapper.EsDeviceMapper;
import com.ganmou.mapper.EsDeviceRealTime;
import com.ganmou.mapper.PriceStrategyMapper;
import com.ganmou.mapper.RevenueRecordMapper;
import com.ganmou.pojo.ChargeStrategy;
import com.ganmou.pojo.DeviceRealtime;
import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.pojo.EsRevenueRecord;
import com.ganmou.pojo.PriceStrategy;
import com.ganmou.service.alert.AlertHandler;
import com.ganmou.service.alert.AlertRuleEngine;
import com.ganmou.service.alert.DeviceDataSimulator;
import com.ganmou.service.alert.DeviceStateManager;
import com.ganmou.util.DeviceData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;



@Slf4j
@Component
@Transactional(propagation = Propagation.REQUIRED)
public class DigitalSimulationConfig {


    @Autowired
    private EsDeviceRealTime DeviceRealTime;
    @Autowired
    private  EsDeviceMapper esDeviceMapper;
    @Autowired
    private DeviceStateManager stateManager;
    @Autowired
    private  RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private DeviceDataSimulator simulator;
    @Autowired
    private AlertRuleEngine ruleEngine;
    @Autowired
    private AlertHandler alertHandler;
    @Autowired
    private PriceStrategyMapper priceStrategyMapper;
    @Autowired
    private RevenueRecordMapper revenueRecordMapper;
    @Autowired
    private ChargeStrategyMapper chargeStrategyMapper;

    // 每30秒执行一次
    @Scheduled(fixedRate = 30000)

    public void runmodel() {
        // 获取所有运行中的设备（status 1或3）
        List<DeviceRealtime> devices = DeviceRealTime.selectList(
                new LambdaQueryWrapper<DeviceRealtime>()
                        .in(DeviceRealtime::getStatus, 1, 3)
        );
        if (devices.isEmpty()) return;

        Map<String, EsDeviceInfo> deviceInfoMap = getAllDeviceInfo();

        // 加载充放电策略，用于控制仿真方向
        List<ChargeStrategy> chargeStrategies = chargeStrategyMapper.selectList(null);

        for (DeviceRealtime realtime : devices) {
            String deviceCode = realtime.getDeviceCode();
            EsDeviceInfo info = deviceInfoMap.get(deviceCode);
            if (info == null){
                log.warn("设备{}已停机", deviceCode);
                continue;
            };

            // 根据滞回逻辑 + SOC 确定充放电方向
            // SOC在数据库中存储为0-1小数，需转为0-100百分比给仿真引擎
            double currentSoc = realtime.getSoc() != null ? realtime.getSoc().doubleValue() * 100.0 : 50.0;
            int previousRunningStatus = realtime.getRunningStatus() != null ? realtime.getRunningStatus() : 0;
            int strategyDirection = determineDirection(chargeStrategies, deviceCode, currentSoc, previousRunningStatus);

            // 1. 模拟数据
            DeviceData data = simulator.dataSimulator(info, strategyDirection, currentSoc);

            // 2. 更新实时数据字段
            realtime.setVoltage(BigDecimal.valueOf(data.getVoltage()));
            realtime.setCurrent(BigDecimal.valueOf(data.getCurrent()));
            realtime.setPower(BigDecimal.valueOf(data.getPower()));
            realtime.setTemperature(BigDecimal.valueOf(data.getTemp()));
            realtime.setSoc(BigDecimal.valueOf(data.getSoc()));


            // 3. 计算运行模式(先基于原始的status来判断异常)
            RunningMode mode = stateManager.calculateRunningMode(data, info, realtime.getStatus());

            //获取告警
            List<Alert> orinalAlerts = ruleEngine.evaluate(data, info, mode);
            log.info("设备{}的告警为{}", deviceCode, orinalAlerts);
            boolean hasAlert = !orinalAlerts.isEmpty();

            //遍历告警，修改设备的status
            if(hasAlert){
                for (Alert orinalAlert : orinalAlerts) {
                    alertHandler.handle(orinalAlert, info);
                }
                // 步骤2：筛选最高优先级告警（关键）
                Alert highestAlert = orinalAlerts.stream()
                        .max((a1, a2) -> {
                            int p1 = alertHandler.getSeverityPriority(a1.getSeverity());
                            int p2 = alertHandler.getSeverityPriority(a2.getSeverity());
                            return Integer.compare(p1, p2);
                        })
                        // 处理没有最高优先级告警的情况
                        .orElse(null);

                // 步骤3：仅用最高优先级告警修改状态（只改一次，不覆盖）
                if (highestAlert != null) {
                    log.error("执行设置设备status");
                    alertHandler.setDeviceStatus(highestAlert, realtime, info);
                }
            }
            else{
                log.error("没有Alert");
             realtime.setStatus(DeviceStatus.RUNNING.getCode());
            }

            //根据最新的status获取runningstatus
            RunningMode lastrunningMOde = stateManager.calculateRunningMode(data, info, realtime.getStatus());
            realtime.setRunningStatus(lastrunningMOde.getCode());

            // 4. 健康度
            double health = stateManager.calculateHealth(data, info);
            realtime.setHealth(BigDecimal.valueOf(health));

            // 5. 收益计算：根据当前电价策略和实时功率计算收益，写入es_revenue_record
            calculateAndRecordRevenue(deviceCode, data, realtime.getRunningStatus());

            // 6. 更新数据库
            realtime.setCollectTime(new Date());
            QueryWrapper<DeviceRealtime> wrapper = new QueryWrapper<>();
            wrapper.eq("device_code", deviceCode);
            realtime.setId(null); // 避免主键冲突

            //获取当前设备的电压还有状态
            log.info("设备{}的实时数据为:状态：{}，电压：{},电流:{},功率：{}，运行状态:{}",
                    deviceCode, realtime.getStatus(), realtime.getVoltage(), realtime.getCurrent(), realtime.getPower(), realtime.getRunningStatus());

            DeviceRealTime.update(realtime, wrapper);
        }

    }


    //获取随机生成的数据
   /* private  Map<String, Double> getRandomData(Double underVoltage, Double overVoltage, Double overCurrent,  Double overTemp) {
        Map<String, Double> dataMap = new HashMap<>();

        //获取随机的电压
        Double voltage = underVoltage + (Math.random() * (overVoltage - underVoltage));
        dataMap.put("Voltage", voltage);

        //获取随机的电流
        Double current= overCurrent * Math.random();
        dataMap.put("Current", current);


        //获取随机的温度
        Double temp= overTemp * Math.random();
        dataMap.put("Temp", temp);

        dataMap.put("Power", (voltage * current)/1000);

        dataMap.put("soc", mockSoc());




        return dataMap;
    }*/



    //模拟SOC
    /*private  Double mockSoc() {
        double soc;
        double random = Math.random();

        if (random < 0.8) {
            // 80% 情况：正常电量 40~80
            soc = 40 + Math.random() * 40;
        } else if (random < 0.9) {
            // 10%：低电量 20~40
            soc = 20 + Math.random() * 20;
        } else {
            // 10%：高电量 80~100
            soc = 80 + Math.random() * 20;
        }

        return Double.valueOf(soc);
    }*/



    //获取所有设备的静态信息
    public  Map<String, EsDeviceInfo> getAllDeviceInfo() {
        //先从redis中获取设备信息
        Map<String, EsDeviceInfo> deviceInfoMap = (Map<String, EsDeviceInfo>) redisTemplate.opsForValue().get("device:baseinfo:all");
        if (deviceInfoMap == null) {
            log.info("从数据库中获取设备信息");
            List<EsDeviceInfo> list = esDeviceMapper.selectList(null);
            Map<String, EsDeviceInfo> map = new HashMap<>();
            for (EsDeviceInfo esDeviceInfo : list) {
                map.put(esDeviceInfo.getDeviceCode(), esDeviceInfo);
            }
            deviceInfoMap = map;
            redisTemplate.opsForValue().set("device:baseinfo:all", map, 24, TimeUnit.HOURS);
        }

        return deviceInfoMap;
    }

    /**
     * 综合滞回 + 凌晨策略确定充放电方向
     * - 日间：充电至75%转放电，放电至10%转充电（滞回）
     * - 凌晨充电窗口：20%设备且SOC>30%放电赚收益，SOC<5%强制充电
     */
    private int determineDirection(List<ChargeStrategy> strategies, String deviceCode,
                                    double currentSoc, int previousRunningStatus) {
        boolean isNightChargeWindow = isInNightChargeWindow(strategies);

        if (isNightChargeWindow) {
            // 凌晨充电窗口特殊策略
            if (currentSoc < 15) {
                return 1; // SOC较低，强制充电保护电池
            }
            int hash = Math.abs(deviceCode.hashCode()) % 100;
            if (hash < 20 && currentSoc > 30) {
                return -1; // 20%设备且SOC>30%，放电赚取收益
            }
        }

        // 滞回逻辑
        if (previousRunningStatus == RunningMode.CHARGING.getCode()) {
            // 当前在充电：充到75%再转放电
            return currentSoc >= 75 ? -1 : 1;
        } else if (previousRunningStatus == RunningMode.DISCHARGING.getCode()) {
            // 当前在放电：放到25%再转充电
            return currentSoc <= 25 ? 1 : -1;
        } else {
            // 待机/停机：按SOC决定初始方向
            return currentSoc < 25 ? 1 : -1;
        }
    }

    /**
     * 判断当前时间是否在充电策略的充电窗口内（即凌晨低价充电时段）
     */
    private boolean isInNightChargeWindow(List<ChargeStrategy> strategies) {
        LocalTime now = LocalTime.now();
        for (ChargeStrategy cs : strategies) {
            try {
                LocalTime chargeStart = LocalTime.parse(cs.getChargeStart());
                LocalTime chargeEnd = LocalTime.parse(cs.getChargeEnd());
                if (isTimeInRange(now, chargeStart, chargeEnd)) {
                    return true;
                }
            } catch (Exception e) {
                // ignore
            }
        }
        return false;
    }

    /**
     * 判断当前时间是否在给定的时间范围内，支持跨日时段
     */
    private boolean isTimeInRange(LocalTime now, LocalTime start, LocalTime end) {
        if (start.isBefore(end)) {
            return !now.isBefore(start) && now.isBefore(end);
        } else {
            // 跨日时段，如 22:00 - 06:00
            return !now.isBefore(start) || now.isBefore(end);
        }
    }

    /**
     * 根据当前时间匹配电价策略，计算30秒间隔的充放电收益，累加到es_revenue_record
     * 光伏自发电模式：充电成本为零（太阳能自发自用），放电收益 = 放电电量 × 当前电价
     * @param deviceCode 设备编号
     * @param data 当前模拟生成的设备数据（含功率kW）
     * @param runningStatus 当前运行模式（0待机/1充电/2放电/3停机）
     */
    private void calculateAndRecordRevenue(String deviceCode, DeviceData data, int runningStatus) {
        try {
            // 待机或停机不产生收益
            if (runningStatus == 0 || runningStatus == 3) {
                return;
            }

            // 获取当前时段电价
            PriceStrategy currentPrice = getCurrentPeriodPrice();
            if (currentPrice == null) {
                log.debug("设备{}未匹配到当前时段电价策略，跳过收益计算", deviceCode);
                return;
            }

            // 30秒间隔的电量(kWh) = 功率(kW) * (30/3600)小时
            double powerKw = Math.abs(data.getPower());
            double energyKwh = powerKw * (30.0 / 3600.0);
            BigDecimal price = currentPrice.getPrice();
            String periodType = currentPrice.getPeriodType();

            BigDecimal chargeKwh = BigDecimal.ZERO;
            BigDecimal dischargeKwh = BigDecimal.ZERO;
            BigDecimal revenue = BigDecimal.ZERO;

            if (runningStatus == 2) {
                // 放电：产生收益 = 放电电量 × 电价
                dischargeKwh = BigDecimal.valueOf(energyKwh);
                revenue = BigDecimal.valueOf(energyKwh).multiply(price);
            } else if (runningStatus == 1) {
                // 充电：光伏自发电，成本为零，仅记录充电量
                chargeKwh = BigDecimal.valueOf(energyKwh);
                revenue = BigDecimal.ZERO;
            }

            // 累加到当前小时的记录
            LocalDate today = LocalDate.now();
            int currentHour = LocalTime.now().getHour();
            Date recordDate = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());

            // 查询是否已有当前设备+日期+小时+时段类型的记录
            QueryWrapper<EsRevenueRecord> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("device_code", deviceCode)
                    .eq("record_date", recordDate)
                    .eq("record_hour", currentHour)
                    .eq("period_type", periodType);
            EsRevenueRecord existing = revenueRecordMapper.selectOne(queryWrapper);

            if (existing != null) {
                // 累加
                existing.setChargeKwh(existing.getChargeKwh().add(chargeKwh));
                existing.setDischargeKwh(existing.getDischargeKwh().add(dischargeKwh));
                existing.setRevenue(existing.getRevenue().add(revenue));
                existing.setCreateTime(new Date());
                revenueRecordMapper.updateById(existing);
                log.debug("设备{}累加收益记录 - 时段: {}, 本次收益: {}, 累计收益: {}",
                        deviceCode, periodType, revenue.setScale(4, RoundingMode.HALF_UP),
                        existing.getRevenue().setScale(4, RoundingMode.HALF_UP));
            } else {
                // 新增
                EsRevenueRecord record = new EsRevenueRecord();
                record.setDeviceCode(deviceCode);
                record.setPeriodType(periodType);
                record.setChargeKwh(chargeKwh);
                record.setDischargeKwh(dischargeKwh);
                record.setPrice(price);
                record.setRevenue(revenue);
                record.setRecordDate(recordDate);
                record.setRecordHour(currentHour);
                record.setCreateTime(new Date());
                revenueRecordMapper.insert(record);
                log.info("设备{}创建新的收益记录 - 时段: {}, 当前小时: {}, 收益: {}",
                        deviceCode, periodType, currentHour, revenue.setScale(4, RoundingMode.HALF_UP));
            }
        } catch (Exception e) {
            log.error("设备{}收益计算异常", deviceCode, e);
        }
    }

    /**
     * 根据当前时间匹配对应的电价策略时段
     * @return 匹配到的PriceStrategy，未匹配返回null
     */
    private PriceStrategy getCurrentPeriodPrice() {
        LocalTime now = LocalTime.now();
        List<PriceStrategy> strategies = priceStrategyMapper.selectList(null);
        for (PriceStrategy ps : strategies) {
            try {
                LocalTime start = LocalTime.parse(ps.getStartTime());
                LocalTime end = LocalTime.parse(ps.getEndTime());
                if (start.isBefore(end)) {
                    // 普通时段，如 08:00 - 22:00
                    if (!now.isBefore(start) && now.isBefore(end)) {
                        return ps;
                    }
                } else {
                    // 跨日时段，如 22:00 - 08:00
                    if (!now.isBefore(start) || now.isBefore(end)) {
                        return ps;
                    }
                }
            } catch (Exception e) {
                log.warn("解析电价策略时间失败: {}-{}", ps.getStartTime(), ps.getEndTime());
            }
        }
        return null;
    }
}
