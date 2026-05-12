package com.ganmou.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;

@TableName(value = "es_charge_strategy")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Component
public class ChargeStrategy {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String mode;

    private String chargeStart;

    private String chargeEnd;

    private String dischargeStart;

    private String dischargeEnd;

    private Integer minSoc;

    private Date createTime;

    private Date updateTime;
}
