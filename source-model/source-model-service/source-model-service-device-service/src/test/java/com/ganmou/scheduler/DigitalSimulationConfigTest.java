package com.ganmou.scheduler;

import com.ganmou.enums.RunningMode;
import com.ganmou.pojo.ChargeStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DigitalSimulationConfig - 滞回方向判定")
class DigitalSimulationConfigTest {

    private DigitalSimulationConfig config;

    @BeforeEach
    void setUp() {
        config = new DigitalSimulationConfig();
    }

    /**
     * 通过反射调用私有方法 determineDirection
     */
    private int invokeDetermineDirection(List<ChargeStrategy> strategies, String deviceCode,
                                         double currentSoc, int previousRunningStatus) throws Exception {
        Method method = DigitalSimulationConfig.class.getDeclaredMethod(
                "determineDirection", List.class, String.class, double.class, int.class);
        method.setAccessible(true);
        return (int) method.invoke(config, strategies, deviceCode, currentSoc, previousRunningStatus);
    }

    // ── 日间滞回测试（空策略列表 = isInNightChargeWindow 返回 false）──

    @Test
    @DisplayName("充电中 + SOC<75% → 继续充电(1)")
    void shouldContinueChargingWhenBelow75() throws Exception {
        int result = invokeDetermineDirection(
                Collections.emptyList(), "ESS-001", 50.0, RunningMode.CHARGING.getCode());
        assertEquals(1, result);
    }

    @Test
    @DisplayName("充电中 + SOC=75% → 切换放电(-1)")
    void shouldSwitchToDischargeAt75() throws Exception {
        int result = invokeDetermineDirection(
                Collections.emptyList(), "ESS-001", 75.0, RunningMode.CHARGING.getCode());
        assertEquals(-1, result);
    }

    @Test
    @DisplayName("充电中 + SOC>75% → 放电(-1)")
    void shouldDischargeAbove75() throws Exception {
        int result = invokeDetermineDirection(
                Collections.emptyList(), "ESS-001", 80.0, RunningMode.CHARGING.getCode());
        assertEquals(-1, result);
    }

    @Test
    @DisplayName("放电中 + SOC>10% → 继续放电(-1)")
    void shouldContinueDischargingAbove10() throws Exception {
        int result = invokeDetermineDirection(
                Collections.emptyList(), "ESS-001", 50.0, RunningMode.DISCHARGING.getCode());
        assertEquals(-1, result);
    }

    @Test
    @DisplayName("放电中 + SOC=10% → 切换充电(1)")
    void shouldSwitchToChargeAt10() throws Exception {
        int result = invokeDetermineDirection(
                Collections.emptyList(), "ESS-001", 10.0, RunningMode.DISCHARGING.getCode());
        assertEquals(1, result);
    }

    @Test
    @DisplayName("放电中 + SOC<10% → 充电(1)")
    void shouldChargeBelow10() throws Exception {
        int result = invokeDetermineDirection(
                Collections.emptyList(), "ESS-001", 7.0, RunningMode.DISCHARGING.getCode());
        assertEquals(1, result);
    }

    @Test
    @DisplayName("待机 + SOC<10% → 充电(1)")
    void shouldStartChargingWhenIdleAndLowSoc() throws Exception {
        int result = invokeDetermineDirection(
                Collections.emptyList(), "ESS-001", 8.0, RunningMode.IDLE.getCode());
        assertEquals(1, result);
    }

    @Test
    @DisplayName("待机 + SOC>=10% → 放电(-1)")
    void shouldStartDischargingWhenIdleAndAdequateSoc() throws Exception {
        int result = invokeDetermineDirection(
                Collections.emptyList(), "ESS-001", 50.0, RunningMode.IDLE.getCode());
        assertEquals(-1, result);
    }

    @Test
    @DisplayName("首次启动(SOC≈50%, 无历史状态) → 放电(-1)")
    void shouldDischargeOnFirstRunWithAdequateSoc() throws Exception {
        // 模拟设备首次上线: runningStatus=0(IDLE), SOC=50%
        int result = invokeDetermineDirection(
                Collections.emptyList(), "ESS-001", 50.0, 0);
        assertEquals(-1, result);
    }

    // ── 凌晨窗口测试 ──

    @Test
    @DisplayName("凌晨窗口 + SOC<5% → 强制充电(1)")
    void shouldForceChargeWhenVeryLowInNightWindow() throws Exception {
        List<ChargeStrategy> strategies = createAllDayChargeStrategy();
        int result = invokeDetermineDirection(
                strategies, "ESS-001", 4.0, RunningMode.DISCHARGING.getCode());
        assertEquals(1, result, "凌晨SOC<5%必须充电保护电池");
    }

    @Test
    @DisplayName("凌晨窗口 + SOC>30% + hash前20 → 放电(-1)")
    void shouldDischargeFor20PercentDevicesInNightWindow() throws Exception {
        List<ChargeStrategy> strategies = createAllDayChargeStrategy();
        // 找到hash值落在前20%的设备
        String dischargeDevice = findDeviceInTop20Percent();
        assertNotNull(dischargeDevice, "应存在hash前20%的设备");

        int result = invokeDetermineDirection(
                strategies, dischargeDevice, 50.0, RunningMode.CHARGING.getCode());
        assertEquals(-1, result,
                "凌晨窗口: 20%设备且SOC>30%应放电赚收益, device=" + dischargeDevice);
    }

    @Test
    @DisplayName("凌晨窗口 + SOC>5% + 80%设备 → 走滞回逻辑")
    void shouldFollowHysteresisFor80PercentDevicesInNightWindow() throws Exception {
        List<ChargeStrategy> strategies = createAllDayChargeStrategy();
        // 找到一个hash在80%范围内的设备
        String chargingDevice = findDeviceInBottom80Percent();
        assertNotNull(chargingDevice);

        // SOC=50%, 当前在充电 → 滞回: 继续充电
        int result = invokeDetermineDirection(
                strategies, chargingDevice, 50.0, RunningMode.CHARGING.getCode());
        assertEquals(1, result,
                "凌晨窗口80%设备应走滞回: 充电中SOC<75%继续充电, device=" + chargingDevice);
    }

    @Test
    @DisplayName("滞回完整循环: 充到75%→放→放到10%→充")
    void shouldCompleteFullHysteresisCycle() throws Exception {
        // 模拟完整循环
        double soc = 50.0;
        int status = 0; // idle

        // 首次: idle + SOC=50% → 放电
        int dir = invokeDetermineDirection(Collections.emptyList(), "ESS-001", soc, status);
        assertEquals(-1, dir, "首次启动: SOC=50%应放电");

        // 模拟放电过程直到SOC降到10%
        status = RunningMode.DISCHARGING.getCode();
        for (soc = 50.0; soc > 10.0; soc -= 3.0) {
            dir = invokeDetermineDirection(Collections.emptyList(), "ESS-001", soc, status);
            assertEquals(-1, dir, "放电中SOC=" + String.format("%.0f", soc) + "%应继续放电");
        }

        // SOC降到10%: 切换充电
        dir = invokeDetermineDirection(Collections.emptyList(), "ESS-001", 10.0, status);
        assertEquals(1, dir, "放电中SOC=10%应切换充电");

        // 模拟充电过程直到SOC达到75%
        status = RunningMode.CHARGING.getCode();
        for (soc = 10.0; soc < 75.0; soc += 3.0) {
            dir = invokeDetermineDirection(Collections.emptyList(), "ESS-001", soc, status);
            assertEquals(1, dir, "充电中SOC=" + String.format("%.0f", soc) + "%应继续充电");
        }

        // SOC达到75%: 切换放电
        dir = invokeDetermineDirection(Collections.emptyList(), "ESS-001", 75.0, status);
        assertEquals(-1, dir, "充电中SOC=75%应切换放电");
    }

    // ── 辅助方法 ──

    /** 创建覆盖全天的充电策略，模拟"一直处于凌晨充电窗口" */
    private List<ChargeStrategy> createAllDayChargeStrategy() {
        ChargeStrategy cs = new ChargeStrategy();
        cs.setChargeStart("00:00");
        cs.setChargeEnd("23:59");
        cs.setDischargeStart("23:59");
        cs.setDischargeEnd("00:01");
        cs.setMode("economic");
        cs.setMinSoc(20);
        List<ChargeStrategy> list = new ArrayList<>();
        list.add(cs);
        return list;
    }

    /** 找一个 hashCode % 100 < 20 的设备编号 */
    private String findDeviceInTop20Percent() {
        for (int i = 0; i < 1000; i++) {
            String code = "ESS-" + String.format("%03d", i);
            if (Math.abs(code.hashCode()) % 100 < 20) {
                return code;
            }
        }
        return null;
    }

    /** 找一个 hashCode % 100 >= 20 的设备编号 */
    private String findDeviceInBottom80Percent() {
        for (int i = 0; i < 1000; i++) {
            String code = "ESS-" + String.format("%03d", i);
            if (Math.abs(code.hashCode()) % 100 >= 20) {
                return code;
            }
        }
        return null;
    }
}
