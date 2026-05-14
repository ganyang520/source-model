package com.ganmou.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 告警记录表
 *
 * @TableName es_alert_record
 */
@TableName(value = "es_alert_record")
@Data
@Component
@AllArgsConstructor
@NoArgsConstructor
public class EsAlertRecord {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 设备编码
     */
    private String deviceCode;

    /**
     * 告警类型：UNDER_VOLTAGE, OVER_VOLTAGE, UNDER_CURRENT, OVER_CURRENT, OVER_TEMP
     */
    private String alertType;

    /**
     * 严重级别：CRITICAL, WARNING, INFO
     */
    private String severity;

    /**
     * 触发时的实际值
     */
    private BigDecimal alertValue;

    /**
     * 触发阈值
     */
    private BigDecimal thresholdValue;

    /**
     * 告警发生时间
     */
    private Date alertTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date createdAt;


    /**
     * 已读状态
     */
    private Integer readedStatus;


    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        EsAlertRecord other = (EsAlertRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getDeviceCode() == null ? other.getDeviceCode() == null : this.getDeviceCode().equals(other.getDeviceCode()))
                && (this.getAlertType() == null ? other.getAlertType() == null : this.getAlertType().equals(other.getAlertType()))
                && (this.getSeverity() == null ? other.getSeverity() == null : this.getSeverity().equals(other.getSeverity()))
                && (this.getAlertValue() == null ? other.getAlertValue() == null : this.getAlertValue().equals(other.getAlertValue()))
                && (this.getThresholdValue() == null ? other.getThresholdValue() == null : this.getThresholdValue().equals(other.getThresholdValue()))
                && (this.getAlertTime() == null ? other.getAlertTime() == null : this.getAlertTime().equals(other.getAlertTime()))
                && (this.getRemark() == null ? other.getRemark() == null : this.getRemark().equals(other.getRemark()))
                && (this.getCreatedAt() == null ? other.getCreatedAt() == null : this.getCreatedAt().equals(other.getCreatedAt()))
                && (this.getReadedStatus() == null ? other.getReadedStatus() == null : this.getReadedStatus().equals(other.getReadedStatus()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getDeviceCode() == null) ? 0 : getDeviceCode().hashCode());
        result = prime * result + ((getAlertType() == null) ? 0 : getAlertType().hashCode());
        result = prime * result + ((getSeverity() == null) ? 0 : getSeverity().hashCode());
        result = prime * result + ((getAlertValue() == null) ? 0 : getAlertValue().hashCode());
        result = prime * result + ((getThresholdValue() == null) ? 0 : getThresholdValue().hashCode());
        result = prime * result + ((getAlertTime() == null) ? 0 : getAlertTime().hashCode());
        result = prime * result + ((getRemark() == null) ? 0 : getRemark().hashCode());
        result = prime * result + ((getCreatedAt() == null) ? 0 : getCreatedAt().hashCode());
        result = prime * result + ((getReadedStatus() == null) ? 0 : getReadedStatus().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", deviceCode=").append(deviceCode);
        sb.append(", alertType=").append(alertType);
        sb.append(", severity=").append(severity);
        sb.append(", alertValue=").append(alertValue);
        sb.append(", thresholdValue=").append(thresholdValue);
        sb.append(", alertTime=").append(alertTime);
        sb.append(", remark=").append(remark);
        sb.append(", createdAt=").append(createdAt);
        sb.append(", readedStatus=").append(readedStatus);
        sb.append("]");
        return sb.toString();
    }
}