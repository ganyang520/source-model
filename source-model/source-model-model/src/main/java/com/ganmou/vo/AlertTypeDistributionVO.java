package com.ganmou.vo;


import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data

public class AlertTypeDistributionVO {
   /* @ExcelProperty("告警类型")*/
    private String alertType;      // 如 UNDER_VOLTAGE, OVER_CURRENT 等

/*    @ExcelProperty("次数")*/
    private Integer count;

    /*@ExcelProperty("占比(%)")*/
    private String percentage;     // 如 "25.5%"
}
