package com.ganmou.pojo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 
 * @TableName device_realtime
 */
@TableName(value ="device_realtime")
@Data
@Component
@AllArgsConstructor
@NoArgsConstructor
public class DeviceRealtime {
    /**
     * 设备编号
     */

    private String deviceCode;

    /**
     * 数据采集时间（毫秒级精度）
     */

    private Date collectTime;

    /**
     * 自增主键（仅作备用）
     */
    @TableId
    private Long id;

    /**
     * 设备状态 1-运行 2-停机 3-告警
     */
    private Integer status;

    /**
     * 功率(kW)
     */
    private BigDecimal power;

    /**
     * 电压(V)
     */
    private BigDecimal voltage;

    /**
     * 电流(A)
     */
    private BigDecimal current;

    /**
     * 温度(℃)
     */
    private BigDecimal temperature;

    /**
     * 电池SOC(%)
     */
    private BigDecimal soc;

    /**
     * 健康度(%)
     */
    private BigDecimal health;

    /*
    * 电池充放电状态(0:待机;1:充电；2：放电)
    * */
    private Integer runningStatus;





    public String getDeviceCode() {
        return deviceCode;
    }

    public void setDeviceCode(String deviceCode) {
        this.deviceCode = deviceCode;
    }

    public Date getCollectTime() {
        return collectTime;
    }

    public void setCollectTime(Date collectTime) {
        this.collectTime = collectTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public BigDecimal getPower() {
        return power;
    }

    public void setPower(BigDecimal power) {
        this.power = power;
    }

    public BigDecimal getVoltage() {
        return voltage;
    }

    public void setVoltage(BigDecimal voltage) {
        this.voltage = voltage;
    }

    public BigDecimal getCurrent() {
        return current;
    }

    public void setCurrent(BigDecimal current) {
        this.current = current;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public BigDecimal getSoc() {
        return soc;
    }

    public void setSoc(BigDecimal soc) {
        this.soc = soc;
    }

    public BigDecimal getHealth() {
        return health;
    }

    public void setHealth(BigDecimal health) {
        this.health = health;
    }

    public Integer getRunningStatus() {
        return runningStatus;
    }

    public void setRunningStatus(Integer runningStatus) {
        this.runningStatus = runningStatus;
    }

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
        DeviceRealtime other = (DeviceRealtime) that;
        return (this.getDeviceCode() == null ? other.getDeviceCode() == null : this.getDeviceCode().equals(other.getDeviceCode()))
            && (this.getCollectTime() == null ? other.getCollectTime() == null : this.getCollectTime().equals(other.getCollectTime()))
            && (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
            && (this.getPower() == null ? other.getPower() == null : this.getPower().equals(other.getPower()))
            && (this.getVoltage() == null ? other.getVoltage() == null : this.getVoltage().equals(other.getVoltage()))
            && (this.getCurrent() == null ? other.getCurrent() == null : this.getCurrent().equals(other.getCurrent()))
            && (this.getTemperature() == null ? other.getTemperature() == null : this.getTemperature().equals(other.getTemperature()))
            && (this.getSoc() == null ? other.getSoc() == null : this.getSoc().equals(other.getSoc()))
            && (this.getHealth() == null ? other.getHealth() == null : this.getHealth().equals(other.getHealth()))
            && (this.getRunningStatus() == null ? other.getRunningStatus() == null : this.getRunningStatus().equals(other.getRunningStatus()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getDeviceCode() == null) ? 0 : getDeviceCode().hashCode());
        result = prime * result + ((getCollectTime() == null) ? 0 : getCollectTime().hashCode());
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
        result = prime * result + ((getPower() == null) ? 0 : getPower().hashCode());
        result = prime * result + ((getVoltage() == null) ? 0 : getVoltage().hashCode());
        result = prime * result + ((getCurrent() == null) ? 0 : getCurrent().hashCode());
        result = prime * result + ((getTemperature() == null) ? 0 : getTemperature().hashCode());
        result = prime * result + ((getSoc() == null) ? 0 : getSoc().hashCode());
        result = prime * result + ((getHealth() == null) ? 0 : getHealth().hashCode());
        result = prime * result + ((getRunningStatus() == null) ? 0 : getRunningStatus().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", deviceCode=").append(deviceCode);
        sb.append(", collectTime=").append(collectTime);
        sb.append(", id=").append(id);
        sb.append(", status=").append(status);
        sb.append(", power=").append(power);
        sb.append(", voltage=").append(voltage);
        sb.append(", current=").append(current);
        sb.append(", temperature=").append(temperature);
        sb.append(", soc=").append(soc);
        sb.append(", health=").append(health);
        sb.append(", runningStatus=").append(runningStatus);
        sb.append("]");
        return sb.toString();
    }
}