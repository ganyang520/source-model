package com.ganmou.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import org.springframework.stereotype.Component;

/**
 * 告警记录表
 * @TableName es_alarm
 */
@TableName(value ="es_alarm")
@Data
@Component
public class EsAlarm implements Serializable {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联设备ID
     */
    private Long deviceId;

    /**
     * 冗余设备编码(便于查询)
     */
    private String deviceCode;

    /**
     * 类型:OVER_VOLTAGE-过压,UNDER_VOLTAGE-欠压,OVER_TEMP-过温
     */
    private String alarmType;

    /**
     * 级别:1-一般 2-严重 3-紧急
     */
    private Integer alarmLevel;

    /**
     * 触发时的实际值
     */
    private BigDecimal alarmValue;

    /**
     * 触发阈值
     */
    private BigDecimal threshold;

    /**
     * 告警描述
     */
    private String description;

    /**
     * 处理状态:0-未处理 1-已处理
     */
    private Integer handled;

    /**
     * 处理人
     */
    private String handledBy;

    /**
     * 处理备注
     */
    private String handledNote;

    /**
     * 告警触发时间
     */
    private Date alarmTime;

    /**
     * 处理时间
     */
    private Date handleTime;

    /**
     * 
     */
    private Date createTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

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
        EsAlarm other = (EsAlarm) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getDeviceId() == null ? other.getDeviceId() == null : this.getDeviceId().equals(other.getDeviceId()))
            && (this.getDeviceCode() == null ? other.getDeviceCode() == null : this.getDeviceCode().equals(other.getDeviceCode()))
            && (this.getAlarmType() == null ? other.getAlarmType() == null : this.getAlarmType().equals(other.getAlarmType()))
            && (this.getAlarmLevel() == null ? other.getAlarmLevel() == null : this.getAlarmLevel().equals(other.getAlarmLevel()))
            && (this.getAlarmValue() == null ? other.getAlarmValue() == null : this.getAlarmValue().equals(other.getAlarmValue()))
            && (this.getThreshold() == null ? other.getThreshold() == null : this.getThreshold().equals(other.getThreshold()))
            && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()))
            && (this.getHandled() == null ? other.getHandled() == null : this.getHandled().equals(other.getHandled()))
            && (this.getHandledBy() == null ? other.getHandledBy() == null : this.getHandledBy().equals(other.getHandledBy()))
            && (this.getHandledNote() == null ? other.getHandledNote() == null : this.getHandledNote().equals(other.getHandledNote()))
            && (this.getAlarmTime() == null ? other.getAlarmTime() == null : this.getAlarmTime().equals(other.getAlarmTime()))
            && (this.getHandleTime() == null ? other.getHandleTime() == null : this.getHandleTime().equals(other.getHandleTime()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getDeviceId() == null) ? 0 : getDeviceId().hashCode());
        result = prime * result + ((getDeviceCode() == null) ? 0 : getDeviceCode().hashCode());
        result = prime * result + ((getAlarmType() == null) ? 0 : getAlarmType().hashCode());
        result = prime * result + ((getAlarmLevel() == null) ? 0 : getAlarmLevel().hashCode());
        result = prime * result + ((getAlarmValue() == null) ? 0 : getAlarmValue().hashCode());
        result = prime * result + ((getThreshold() == null) ? 0 : getThreshold().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        result = prime * result + ((getHandled() == null) ? 0 : getHandled().hashCode());
        result = prime * result + ((getHandledBy() == null) ? 0 : getHandledBy().hashCode());
        result = prime * result + ((getHandledNote() == null) ? 0 : getHandledNote().hashCode());
        result = prime * result + ((getAlarmTime() == null) ? 0 : getAlarmTime().hashCode());
        result = prime * result + ((getHandleTime() == null) ? 0 : getHandleTime().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", deviceId=").append(deviceId);
        sb.append(", deviceCode=").append(deviceCode);
        sb.append(", alarmType=").append(alarmType);
        sb.append(", alarmLevel=").append(alarmLevel);
        sb.append(", alarmValue=").append(alarmValue);
        sb.append(", threshold=").append(threshold);
        sb.append(", description=").append(description);
        sb.append(", handled=").append(handled);
        sb.append(", handledBy=").append(handledBy);
        sb.append(", handledNote=").append(handledNote);
        sb.append(", alarmTime=").append(alarmTime);
        sb.append(", handleTime=").append(handleTime);
        sb.append(", createTime=").append(createTime);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }
}