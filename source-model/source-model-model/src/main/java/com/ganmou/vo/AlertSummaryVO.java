package com.ganmou.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class AlertSummaryVO {
/*
    @ExcelProperty("总告警次数")
*/
    private Integer totalAlerts;

/*
    @ExcelProperty("严重告警数(CRITICAL)")
*/
    private Integer criticalCount;

   /* @ExcelProperty("一般告警数(WARNING)")*/
    private Integer warningCount;

    /*@ExcelProperty("已处理严重告警数")*/
    private Integer resolvedCriticalCount;

   /* @ExcelProperty("未处理严重告警数")*/
    private Integer unresolvedCriticalCount;
}
