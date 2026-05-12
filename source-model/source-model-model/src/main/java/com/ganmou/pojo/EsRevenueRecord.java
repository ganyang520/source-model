package com.ganmou.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;

@TableName(value = "es_revenue_record")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Component
public class EsRevenueRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String deviceCode;

    private String periodType;

    private BigDecimal chargeKwh;

    private BigDecimal dischargeKwh;

    private BigDecimal price;

    private BigDecimal revenue;

    private Date recordDate;

    private Integer recordHour;

    private Date createTime;
}
