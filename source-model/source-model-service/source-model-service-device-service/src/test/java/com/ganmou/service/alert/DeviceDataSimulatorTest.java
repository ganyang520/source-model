package com.ganmou.service.alert;

import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.util.DeviceData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DeviceDataSimulator - SOC跟踪与方向")
class DeviceDataSimulatorTest {

    private DeviceDataSimulator simulator;
    private EsDeviceInfo deviceInfo;

    @BeforeEach
    void setUp() {
        simulator = new DeviceDataSimulator();
        deviceInfo = new EsDeviceInfo();
        deviceInfo.setUnderVoltage(300.0);
        deviceInfo.setOverVoltage(500.0);
        deviceInfo.setUnderCurrent(0.0);
        deviceInfo.setOverCurrent(100.0);
        deviceInfo.setMaxPower(BigDecimal.valueOf(50));
        deviceInfo.setDeviceCode("ESS-TEST-01");
    }

    @Test
    @DisplayName("充电方向 → SOC应上升")
    void shouldIncreaseSocWhenCharging() {
        double initialSoc = 50.0; // 百分比
        DeviceData data = simulator.dataSimulator(deviceInfo, 1, initialSoc);

        // SOC值存储为0-1小数
        assertTrue(data.getSoc() > 0.50,
                "充电后SOC应高于初始50%: 实际 " + String.format("%.2f", data.getSoc() * 100) + "%");
        assertTrue(data.getCurrent() > 0, "充电时电流应为正");
        assertTrue(data.getPower() > 0, "充电时功率应为正");
    }

    @Test
    @DisplayName("放电方向 → SOC应下降")
    void shouldDecreaseSocWhenDischarging() {
        double initialSoc = 50.0;
        DeviceData data = simulator.dataSimulator(deviceInfo, -1, initialSoc);

        assertTrue(data.getSoc() < 0.50,
                "放电后SOC应低于初始50%: 实际 " + String.format("%.2f", data.getSoc() * 100) + "%");
        assertTrue(data.getCurrent() < 0, "放电时电流应为负");
        assertTrue(data.getPower() < 0, "放电时功率应为负");
    }

    @Test
    @DisplayName("SOC上限不应超过95%")
    void shouldClampSocAtUpperBound() {
        double nearMax = 94.0;
        for (int i = 0; i < 10; i++) {
            DeviceData data = simulator.dataSimulator(deviceInfo, 1, nearMax);
            assertTrue(data.getSoc() <= 0.95,
                    "SOC不应超过95%: " + String.format("%.2f", data.getSoc() * 100) + "%");
        }
    }

    @Test
    @DisplayName("SOC下限不应低于3%")
    void shouldClampSocAtLowerBound() {
        double nearMin = 4.0;
        for (int i = 0; i < 10; i++) {
            DeviceData data = simulator.dataSimulator(deviceInfo, -1, nearMin);
            assertTrue(data.getSoc() >= 0.03,
                    "SOC不应低于3%: " + String.format("%.2f", data.getSoc() * 100) + "%");
        }
    }

    @Test
    @DisplayName("方向=0时随机分配充放电方向")
    void shouldUseRandomDirectionWhenDirectionIsZero() {
        int positiveCount = 0;
        int negativeCount = 0;
        for (int i = 0; i < 50; i++) {
            DeviceData data = simulator.dataSimulator(deviceInfo, 0, 50.0);
            if (data.getCurrent() > 0) positiveCount++;
            else negativeCount++;
        }
        // 50次里不太可能全部同向
        assertTrue(positiveCount > 0, "随机方向应有充电");
        assertTrue(negativeCount > 0, "随机方向应有放电");
    }

    @Test
    @DisplayName("SOC值以0-1小数返回，供数据库存储")
    void shouldReturnSocInDecimalScale() {
        DeviceData data = simulator.dataSimulator(deviceInfo, 1, 50.0);
        assertTrue(data.getSoc() >= 0.0 && data.getSoc() <= 1.0,
                "SOC应为0-1小数: " + data.getSoc());
    }

    @Test
    @DisplayName("长时间充电SOC持续增长")
    void shouldAccumulateSocOverMultipleChargeCycles() {
        double soc = 20.0;
        for (int i = 0; i < 20; i++) {
            DeviceData data = simulator.dataSimulator(deviceInfo, 1, soc);
            soc = data.getSoc() * 100; // 转回百分比给下一轮
            if (soc >= 75) break;
        }
        assertTrue(soc >= 75,
                "连续充电20次后SOC应达到75%: 实际 " + String.format("%.1f", soc) + "%");
    }

    @Test
    @DisplayName("长时间放电SOC持续下降")
    void shouldDepleteSocOverMultipleDischargeCycles() {
        double soc = 50.0;
        for (int i = 0; i < 20; i++) {
            DeviceData data = simulator.dataSimulator(deviceInfo, -1, soc);
            soc = data.getSoc() * 100;
            if (soc <= 10) break;
        }
        assertTrue(soc <= 10,
                "连续放电20次后SOC应降至10%: 实际 " + String.format("%.1f", soc) + "%");
    }
}
