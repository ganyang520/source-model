package com.ganmou.strage.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.ganmou.enums.SearchType;
import com.ganmou.pojo.EsAlertRecord;
import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.strage.DeviceSearchStrage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static org.yaml.snakeyaml.tokens.Token.ID.Value;


@Component
@Slf4j
public class DeviceCodeSearchStrage implements DeviceSearchStrage {
    @Override
    public boolean surpport(SearchType type) {
        return SearchType.DEVICE_CODE.equals(type);
    }


    //查询设备编号策略
    @Override
    public void buildQuery(LambdaQueryWrapper<EsDeviceInfo> wrapper, String Value, String userName) {
        log.info("执行查询设备编号策略");
        wrapper.apply("EXISTS(" +
                        "select 1 from es_user u " +
                        "where  u.id = es_device_info.primary_user_id " +
                        "and u.username={0})"
                ,userName);

        //当有类型没有查询条件的时候，返回所有数据
        if(StringUtils.isNotBlank( Value)){
            wrapper.and(w->w.like(EsDeviceInfo::getDeviceCode,Value));
        }

    }

    //查询告警设备编号策略
    @Override
    public void builAlertQuery(LambdaQueryWrapper<EsAlertRecord> wrapper, String value, String username) {
        log.info("执行查询设备编号策略");
        wrapper.apply("EXISTS(" +
                        "select 1 from es_user u " +
                " inner join es_device_info on u.id = es_device_info.primary_user_id " +
                        "where  " +
                        "u.username={0})"
                ,username);

        //当有类型没有查询数据条件的时候，返回所有数据，{当这个value为空时不会进入这个方法}
        if(StringUtils.isNotBlank(value)){
            wrapper.and(w->w.like(EsAlertRecord::getDeviceCode,value));
        }
    }


}
