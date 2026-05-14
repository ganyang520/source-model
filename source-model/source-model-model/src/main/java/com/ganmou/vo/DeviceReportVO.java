package com.ganmou.vo;


import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.util.Date;

@Data

public class DeviceReportVO {
    /*@ExcelProperty("设备编码")*/
    private String deviceCode;

    /*@ExcelProperty("设备名称")*/
    private String deviceName;

    /*@ExcelProperty("设备所在区域")*/
    private String region;

    /*@ExcelProperty("当前状态")*/
    private String running_status;          // RUNNING / ALARM / STOPPED

    /*@ExcelProperty("健康度")*/
    private Double health;

    /*@ExcelProperty("最后告警时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")*/
    private Date lastAlertTime;

    /*@ExcelProperty("欠压累计告警次数"UNDER_VOLTAGE)*/
    private Integer underVoltage_TotalAlertCount;
    /*@ExcelProperty("过压累计告警次数"OVER_VOLTAGE)*/
    private Integer overVoltage_TotalAlertCount;
    /*@ExcelProperty("欠流累计告警次数"UNDER_current)*/
    private Integer underCurrent_TotalAlertCount;
    /*@ExcelProperty("过流累计告警次数"OVER_current)*/
    private Integer overCurrent_TotalAlertCount;

   /* @ExcelProperty("处理信息")*/
    private String remark;
}
