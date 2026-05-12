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
 * 设备基本信息表
 * @TableName es_device_info
 */
@TableName(value ="es_device_info")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Component
public class EsDeviceInfo {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 设备唯一编码（如ESS-001）
     */
    private String deviceCode;

    /**
     * 设备名称（如储能站#001）
     */
    private String deviceName;

    /**
     * 健康度百分比(0-100)
     */
    private Integer healthScore;

    /**
     * 设备型号（如ESS-100kW/200kWh）
     */
    private String deviceModel;

    /**
     * 额定容量(kWh)
     */
    private BigDecimal ratedCapacity;

    /**
     * 最大功率(kW)
     */
    private BigDecimal maxPower;

    /**
     * 电池类型：磷酸铁锂LFP/三元锂NMC
     */
    private String batteryType;

    /**
     * 区域（如A栋楼顶）
     */
    private String region;

    /**
     * 详细安装地址
     */
    private String installationAddress;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 生产日期
     */
    private Date productionDate;

    /**
     * 安装日期
     */
    private Date installedDate;

    /**
     * 保修期(月)
     */
    private Integer warrantyPeriod;

    /**
     * 制造商
     */
    private String manufacturer;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 主要负责人ID
     */
    private Long primaryUserId;

    /**
     * 次要负责人ID
     */
    private Long secondaryUserId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 创建人ID
     */
    private Long createUserId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 额定电压(V)
     */
    private BigDecimal ratedVoltage;

    /**
     * 额定电流(A)
     */
    private BigDecimal ratedCurrent;

    /**
     *  过压阈值
     */
    private Double overVoltage;

    /**
     * 欠压阈值
     */
    private Double underVoltage;

    /**
     * 过流阈值
     */
    private Double overCurrent;

    /**
     * 超温阈值（例如 75℃）
     */
    private Double overTemp;

    /**
     * 预警温度（例如 60℃）
     */
    private Double warnTemp;

    /**
     * 最低电流
     */
    private Double underCurrent;



    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeviceCode() {
        return deviceCode;
    }

    public void setDeviceCode(String deviceCode) {
        this.deviceCode = deviceCode;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public Integer getHealthScore() {
        return healthScore;
    }

    public void setHealthScore(Integer healthScore) {
        this.healthScore = healthScore;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public BigDecimal getRatedCapacity() {
        return ratedCapacity;
    }

    public void setRatedCapacity(BigDecimal ratedCapacity) {
        this.ratedCapacity = ratedCapacity;
    }

    public BigDecimal getMaxPower() {
        return maxPower;
    }

    public void setMaxPower(BigDecimal maxPower) {
        this.maxPower = maxPower;
    }

    public String getBatteryType() {
        return batteryType;
    }

    public void setBatteryType(String batteryType) {
        this.batteryType = batteryType;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getInstallationAddress() {
        return installationAddress;
    }

    public void setInstallationAddress(String installationAddress) {
        this.installationAddress = installationAddress;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public Date getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(Date productionDate) {
        this.productionDate = productionDate;
    }

    public Date getInstalledDate() {
        return installedDate;
    }

    public void setInstalledDate(Date installedDate) {
        this.installedDate = installedDate;
    }

    public Integer getWarrantyPeriod() {
        return warrantyPeriod;
    }

    public void setWarrantyPeriod(Integer warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public Long getPrimaryUserId() {
        return primaryUserId;
    }

    public void setPrimaryUserId(Long primaryUserId) {
        this.primaryUserId = primaryUserId;
    }

    public Long getSecondaryUserId() {
        return secondaryUserId;
    }

    public void setSecondaryUserId(Long secondaryUserId) {
        this.secondaryUserId = secondaryUserId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Long getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(Long createUserId) {
        this.createUserId = createUserId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public BigDecimal getRatedVoltage() {
        return ratedVoltage;
    }

    public void setRatedVoltage(BigDecimal ratedVoltage) {
        this.ratedVoltage = ratedVoltage;
    }

    public BigDecimal getRatedCurrent() {
        return ratedCurrent;
    }

    public void setRatedCurrent(BigDecimal ratedCurrent) {
        this.ratedCurrent = ratedCurrent;
    }

    public Double getOverVoltage() {
        return overVoltage;
    }

    public void setOverVoltage(Double overVoltage) {
        this.overVoltage = overVoltage;
    }

    public Double getUnderVoltage() {
        return underVoltage;
    }

    public void setUnderVoltage(Double underVoltage) {
        this.underVoltage = underVoltage;
    }

    public Double getOverCurrent() {
        return overCurrent;
    }

    public void setOverCurrent(Double overCurrent) {
        this.overCurrent = overCurrent;
    }

    public Double getOverTemp() {
        return overTemp;
    }

    public void setOverTemp(Double overTemp) {
        this.overTemp = overTemp;
    }

    public Double getWarnTemp() {
        return warnTemp;
    }

    public void setWarnTemp(Double warnTemp) {
        this.warnTemp = warnTemp;
    }

    public Double getUnderCurrent() {
        return underCurrent;
    }

    public void setUnderCurrent(Double underCurrent) {
        this.underCurrent = underCurrent;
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
        EsDeviceInfo other = (EsDeviceInfo) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getDeviceCode() == null ? other.getDeviceCode() == null : this.getDeviceCode().equals(other.getDeviceCode()))
            && (this.getDeviceName() == null ? other.getDeviceName() == null : this.getDeviceName().equals(other.getDeviceName()))
            && (this.getHealthScore() == null ? other.getHealthScore() == null : this.getHealthScore().equals(other.getHealthScore()))
            && (this.getDeviceModel() == null ? other.getDeviceModel() == null : this.getDeviceModel().equals(other.getDeviceModel()))
            && (this.getRatedCapacity() == null ? other.getRatedCapacity() == null : this.getRatedCapacity().equals(other.getRatedCapacity()))
            && (this.getMaxPower() == null ? other.getMaxPower() == null : this.getMaxPower().equals(other.getMaxPower()))
            && (this.getBatteryType() == null ? other.getBatteryType() == null : this.getBatteryType().equals(other.getBatteryType()))
            && (this.getRegion() == null ? other.getRegion() == null : this.getRegion().equals(other.getRegion()))
            && (this.getInstallationAddress() == null ? other.getInstallationAddress() == null : this.getInstallationAddress().equals(other.getInstallationAddress()))
            && (this.getLatitude() == null ? other.getLatitude() == null : this.getLatitude().equals(other.getLatitude()))
            && (this.getLongitude() == null ? other.getLongitude() == null : this.getLongitude().equals(other.getLongitude()))
            && (this.getProductionDate() == null ? other.getProductionDate() == null : this.getProductionDate().equals(other.getProductionDate()))
            && (this.getInstalledDate() == null ? other.getInstalledDate() == null : this.getInstalledDate().equals(other.getInstalledDate()))
            && (this.getWarrantyPeriod() == null ? other.getWarrantyPeriod() == null : this.getWarrantyPeriod().equals(other.getWarrantyPeriod()))
            && (this.getManufacturer() == null ? other.getManufacturer() == null : this.getManufacturer().equals(other.getManufacturer()))
            && (this.getSupplier() == null ? other.getSupplier() == null : this.getSupplier().equals(other.getSupplier()))
            && (this.getPrimaryUserId() == null ? other.getPrimaryUserId() == null : this.getPrimaryUserId().equals(other.getPrimaryUserId()))
            && (this.getSecondaryUserId() == null ? other.getSecondaryUserId() == null : this.getSecondaryUserId().equals(other.getSecondaryUserId()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getCreateUserId() == null ? other.getCreateUserId() == null : this.getCreateUserId().equals(other.getCreateUserId()))
            && (this.getRemark() == null ? other.getRemark() == null : this.getRemark().equals(other.getRemark()))
            && (this.getRatedVoltage() == null ? other.getRatedVoltage() == null : this.getRatedVoltage().equals(other.getRatedVoltage()))
            && (this.getRatedCurrent() == null ? other.getRatedCurrent() == null : this.getRatedCurrent().equals(other.getRatedCurrent()))
            && (this.getOverVoltage() == null ? other.getOverVoltage() == null : this.getOverVoltage().equals(other.getOverVoltage()))
            && (this.getUnderVoltage() == null ? other.getUnderVoltage() == null : this.getUnderVoltage().equals(other.getUnderVoltage()))
            && (this.getOverCurrent() == null ? other.getOverCurrent() == null : this.getOverCurrent().equals(other.getOverCurrent()))
            && (this.getOverTemp() == null ? other.getOverTemp() == null : this.getOverTemp().equals(other.getOverTemp()))
            && (this.getWarnTemp() == null ? other.getWarnTemp() == null : this.getWarnTemp().equals(other.getWarnTemp()))
            && (this.getUnderCurrent() == null ? other.getUnderCurrent() == null : this.getUnderCurrent().equals(other.getUnderCurrent()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getDeviceCode() == null) ? 0 : getDeviceCode().hashCode());
        result = prime * result + ((getDeviceName() == null) ? 0 : getDeviceName().hashCode());
        result = prime * result + ((getHealthScore() == null) ? 0 : getHealthScore().hashCode());
        result = prime * result + ((getDeviceModel() == null) ? 0 : getDeviceModel().hashCode());
        result = prime * result + ((getRatedCapacity() == null) ? 0 : getRatedCapacity().hashCode());
        result = prime * result + ((getMaxPower() == null) ? 0 : getMaxPower().hashCode());
        result = prime * result + ((getBatteryType() == null) ? 0 : getBatteryType().hashCode());
        result = prime * result + ((getRegion() == null) ? 0 : getRegion().hashCode());
        result = prime * result + ((getInstallationAddress() == null) ? 0 : getInstallationAddress().hashCode());
        result = prime * result + ((getLatitude() == null) ? 0 : getLatitude().hashCode());
        result = prime * result + ((getLongitude() == null) ? 0 : getLongitude().hashCode());
        result = prime * result + ((getProductionDate() == null) ? 0 : getProductionDate().hashCode());
        result = prime * result + ((getInstalledDate() == null) ? 0 : getInstalledDate().hashCode());
        result = prime * result + ((getWarrantyPeriod() == null) ? 0 : getWarrantyPeriod().hashCode());
        result = prime * result + ((getManufacturer() == null) ? 0 : getManufacturer().hashCode());
        result = prime * result + ((getSupplier() == null) ? 0 : getSupplier().hashCode());
        result = prime * result + ((getPrimaryUserId() == null) ? 0 : getPrimaryUserId().hashCode());
        result = prime * result + ((getSecondaryUserId() == null) ? 0 : getSecondaryUserId().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getCreateUserId() == null) ? 0 : getCreateUserId().hashCode());
        result = prime * result + ((getRemark() == null) ? 0 : getRemark().hashCode());
        result = prime * result + ((getRatedVoltage() == null) ? 0 : getRatedVoltage().hashCode());
        result = prime * result + ((getRatedCurrent() == null) ? 0 : getRatedCurrent().hashCode());
        result = prime * result + ((getOverVoltage() == null) ? 0 : getOverVoltage().hashCode());
        result = prime * result + ((getUnderVoltage() == null) ? 0 : getUnderVoltage().hashCode());
        result = prime * result + ((getOverCurrent() == null) ? 0 : getOverCurrent().hashCode());
        result = prime * result + ((getOverTemp() == null) ? 0 : getOverTemp().hashCode());
        result = prime * result + ((getWarnTemp() == null) ? 0 : getWarnTemp().hashCode());
        result = prime * result + ((getUnderCurrent() == null) ? 0 : getUnderCurrent().hashCode());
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
        sb.append(", deviceName=").append(deviceName);
        sb.append(", healthScore=").append(healthScore);
        sb.append(", deviceModel=").append(deviceModel);
        sb.append(", ratedCapacity=").append(ratedCapacity);
        sb.append(", maxPower=").append(maxPower);
        sb.append(", batteryType=").append(batteryType);
        sb.append(", region=").append(region);
        sb.append(", installationAddress=").append(installationAddress);
        sb.append(", latitude=").append(latitude);
        sb.append(", longitude=").append(longitude);
        sb.append(", productionDate=").append(productionDate);
        sb.append(", installedDate=").append(installedDate);
        sb.append(", warrantyPeriod=").append(warrantyPeriod);
        sb.append(", manufacturer=").append(manufacturer);
        sb.append(", supplier=").append(supplier);
        sb.append(", primaryUserId=").append(primaryUserId);
        sb.append(", secondaryUserId=").append(secondaryUserId);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", createUserId=").append(createUserId);
        sb.append(", remark=").append(remark);
        sb.append(", ratedVoltage=").append(ratedVoltage);
        sb.append(", ratedCurrent=").append(ratedCurrent);
        sb.append(", overVoltage=").append(overVoltage);
        sb.append(", underVoltage=").append(underVoltage);
        sb.append(", overCurrent=").append(overCurrent);
        sb.append(", overTemp=").append(overTemp);
        sb.append(", warnTemp=").append(warnTemp);
        sb.append("]");
        sb.append(", underCurrent=").append(underCurrent);
        return sb.toString();
    }
}