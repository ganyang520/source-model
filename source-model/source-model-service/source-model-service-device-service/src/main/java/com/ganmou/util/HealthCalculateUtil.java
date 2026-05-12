package com.ganmou.util;


import java.math.BigDecimal;

public class HealthCalculateUtil {

    /**
     * 计算设备健康值 Health (0~100)
     */
    public static Double calculateHealth(
            Double temperature,  // 温度
            Double realVoltage,  // 实时电压
            Double soc,          // 电量
            Double realCurrent,  // 实时电流
            Double overCurrent,   // 过流阈值
            Double underVoltage,  // 欠压阈值
            Double overVoltage    // 过压阈值
    ) {

        // 1. 温度得分 0~100
        int tempScore = getTempScore(temperature.doubleValue());

        // 2. 电压得分
        int voltScore = getVoltScore(realVoltage.doubleValue(), underVoltage.doubleValue(), overVoltage.doubleValue());

        // 3. SOC得分（输入为0~1小数，转为百分比评分）
        int socScore = getSocScore(soc.doubleValue() * 100);

        // 4. 电流得分
        int currScore = getCurrentScore(realCurrent.doubleValue(), overCurrent.doubleValue());

        // 5. 功率得分（简单模拟）
        int powerScore = 100;

        // 最终健康值 = 加权计算
        double health =
                tempScore * 0.30
                        + voltScore * 0.25
                        + socScore * 0.20
                        + currScore * 0.15
                        + powerScore * 0.10;

        return Double.valueOf(health);
    }

    private static int getTempScore(double temp) {
        if (temp <= 50) return 100;
        if (temp <= 60) return 90;
        if (temp <= 75) return 70;
        return 30;
    }

    private static int getVoltScore(double voltage, double under, double over) {
        if (voltage >= under && voltage <= over) return 100;
        if (voltage >= under - 20 && voltage <= over + 20) return 70;
        return 30;
    }

    private static int getSocScore(double soc) {
        if (soc > 20 && soc < 90) return 100;
        if (soc > 10 && soc <= 20 || soc >= 90 && soc < 100) return 70;
        return 30;
    }

    private static int getCurrentScore(double current, double over) {
        return current <= over ? 100 : 30;
    }
}
