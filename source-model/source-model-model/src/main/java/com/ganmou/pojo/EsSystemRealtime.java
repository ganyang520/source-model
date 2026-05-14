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
 * 系统级实时数据表(光伏+储能+负载+电网全景)
 * @TableName es_system_realtime
 */
@TableName(value ="es_system_realtime")
@Data
@Component
public class EsSystemRealtime implements Serializable {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的系统或主设备ID
     */
    private Long deviceId;

    /**
     * 数据时间点
     */
    private Date dataTime;

    /**
     * 光伏瞬时功率(kW), 始终>=0
     */
    private BigDecimal pvPower;

    /**
     * 光伏当日累计发电量(kWh)
     */
    private BigDecimal pvDailyGen;

    /**
     * 负载总用电功率(kW), 始终>=0
     */
    private BigDecimal loadPower;

    /**
     * 储能SOC(% , 0-100)
     */
    private BigDecimal batterySoc;

    /**
     * 储能功率(kW), 正充电, 负放电
     */
    private BigDecimal batteryPower;

    /**
     * 状态:1-充电 2-放电 3-待机
     */
    private Integer batteryStatus;

    /**
     * 与电网交换功率(kW), 正购电, 负售电
     */
    private BigDecimal gridPower;

    /**
     * 当前实时电价(元/kWh)
     */
    private BigDecimal gridPrice;

    /**
     * 光伏自发自用功率(kW)
     */
    private BigDecimal selfUsePower;

    /**
     * 光伏充电功率(kW)
     */
    private BigDecimal chargeFromPv;

    /**
     * 电网充电功率(kW)
     */
    private BigDecimal chargeFromGrid;

    /**
     * 当前瞬时用电成本(元/小时)
     */
    private BigDecimal costNow;

    /**
     * 服务器接收时间
     */
    private Date receiveTime;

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
        EsSystemRealtime other = (EsSystemRealtime) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getDeviceId() == null ? other.getDeviceId() == null : this.getDeviceId().equals(other.getDeviceId()))
            && (this.getDataTime() == null ? other.getDataTime() == null : this.getDataTime().equals(other.getDataTime()))
            && (this.getPvPower() == null ? other.getPvPower() == null : this.getPvPower().equals(other.getPvPower()))
            && (this.getPvDailyGen() == null ? other.getPvDailyGen() == null : this.getPvDailyGen().equals(other.getPvDailyGen()))
            && (this.getLoadPower() == null ? other.getLoadPower() == null : this.getLoadPower().equals(other.getLoadPower()))
            && (this.getBatterySoc() == null ? other.getBatterySoc() == null : this.getBatterySoc().equals(other.getBatterySoc()))
            && (this.getBatteryPower() == null ? other.getBatteryPower() == null : this.getBatteryPower().equals(other.getBatteryPower()))
            && (this.getBatteryStatus() == null ? other.getBatteryStatus() == null : this.getBatteryStatus().equals(other.getBatteryStatus()))
            && (this.getGridPower() == null ? other.getGridPower() == null : this.getGridPower().equals(other.getGridPower()))
            && (this.getGridPrice() == null ? other.getGridPrice() == null : this.getGridPrice().equals(other.getGridPrice()))
            && (this.getSelfUsePower() == null ? other.getSelfUsePower() == null : this.getSelfUsePower().equals(other.getSelfUsePower()))
            && (this.getChargeFromPv() == null ? other.getChargeFromPv() == null : this.getChargeFromPv().equals(other.getChargeFromPv()))
            && (this.getChargeFromGrid() == null ? other.getChargeFromGrid() == null : this.getChargeFromGrid().equals(other.getChargeFromGrid()))
            && (this.getCostNow() == null ? other.getCostNow() == null : this.getCostNow().equals(other.getCostNow()))
            && (this.getReceiveTime() == null ? other.getReceiveTime() == null : this.getReceiveTime().equals(other.getReceiveTime()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getDeviceId() == null) ? 0 : getDeviceId().hashCode());
        result = prime * result + ((getDataTime() == null) ? 0 : getDataTime().hashCode());
        result = prime * result + ((getPvPower() == null) ? 0 : getPvPower().hashCode());
        result = prime * result + ((getPvDailyGen() == null) ? 0 : getPvDailyGen().hashCode());
        result = prime * result + ((getLoadPower() == null) ? 0 : getLoadPower().hashCode());
        result = prime * result + ((getBatterySoc() == null) ? 0 : getBatterySoc().hashCode());
        result = prime * result + ((getBatteryPower() == null) ? 0 : getBatteryPower().hashCode());
        result = prime * result + ((getBatteryStatus() == null) ? 0 : getBatteryStatus().hashCode());
        result = prime * result + ((getGridPower() == null) ? 0 : getGridPower().hashCode());
        result = prime * result + ((getGridPrice() == null) ? 0 : getGridPrice().hashCode());
        result = prime * result + ((getSelfUsePower() == null) ? 0 : getSelfUsePower().hashCode());
        result = prime * result + ((getChargeFromPv() == null) ? 0 : getChargeFromPv().hashCode());
        result = prime * result + ((getChargeFromGrid() == null) ? 0 : getChargeFromGrid().hashCode());
        result = prime * result + ((getCostNow() == null) ? 0 : getCostNow().hashCode());
        result = prime * result + ((getReceiveTime() == null) ? 0 : getReceiveTime().hashCode());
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
        sb.append(", dataTime=").append(dataTime);
        sb.append(", pvPower=").append(pvPower);
        sb.append(", pvDailyGen=").append(pvDailyGen);
        sb.append(", loadPower=").append(loadPower);
        sb.append(", batterySoc=").append(batterySoc);
        sb.append(", batteryPower=").append(batteryPower);
        sb.append(", batteryStatus=").append(batteryStatus);
        sb.append(", gridPower=").append(gridPower);
        sb.append(", gridPrice=").append(gridPrice);
        sb.append(", selfUsePower=").append(selfUsePower);
        sb.append(", chargeFromPv=").append(chargeFromPv);
        sb.append(", chargeFromGrid=").append(chargeFromGrid);
        sb.append(", costNow=").append(costNow);
        sb.append(", receiveTime=").append(receiveTime);
        sb.append(", createTime=").append(createTime);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }
}