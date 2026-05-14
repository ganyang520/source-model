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

@TableName(value = "es_price_strategy")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Component
public class PriceStrategy {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String periodType;

    private String startTime;

    private String endTime;

    private BigDecimal price;

    private Integer isDefault;

    private Date createTime;

    private Date updateTime;
}
