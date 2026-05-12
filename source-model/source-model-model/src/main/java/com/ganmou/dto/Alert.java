package com.ganmou.dto;

import com.ganmou.enums.AlertType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Alert {
    private AlertType type;      // 告警类型
    private double value;        // 触发时的实际值
    private double threshold;    // 阈值
    private String severity;     // 严重级别（可选，也可根据类型推断）


    //三参构造函数
    public Alert(AlertType type, double value, double threshold) {
        this.type = type;
        this.value = value;
        this.threshold = threshold;

        String sev;
        switch (type) {
            case UNDER_VOLTAGE:
            case OVER_CURRENT:
            case OVER_TEMP:
                sev = "CRITICAL";
                break;
            case OVER_VOLTAGE:
            case WARM_TEMP:
            case UNDER_CURRENT:
                sev = "WARNING";
                break;

            default :sev = "INFO";
        }
       this.severity = sev;
    }


    // 可根据类型返回严重级别
    public String getSeverity() {
        if (type == null) {
            return "INFO";
        }
        // 传统switch语句（JDK8完全支持）
        switch (type) {
            case UNDER_VOLTAGE:  // 欠压
            case OVER_CURRENT:   // 过流
            case OVER_TEMP:      // 过温
                return "CRITICAL"; // 严重告警（停机）
            case OVER_VOLTAGE:   // 过压
            case UNDER_CURRENT:  // 欠流
            case WARM_TEMP:      // 告警温
                return "WARNING";  // 警告告警（仅告警）
            default:
                return "INFO";     // 其他（无影响）
        }
    }
}
