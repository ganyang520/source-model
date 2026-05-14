package com.ganmou.strage.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.ganmou.enums.SearchType;
import com.ganmou.pojo.EsAlertRecord;
import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.strage.DeviceSearchStrage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


//根据设备区域查找策略
@Component
@Slf4j
public class DeviceRegionStrage implements DeviceSearchStrage {
    @Override
    public boolean surpport(SearchType type) {
        return SearchType.REGION.equals(type);
    }

    @Override
    public void buildQuery(LambdaQueryWrapper<EsDeviceInfo> wrapper, String Value, String userName) {
       log.info("执行查询设备区域策略");
        wrapper.apply("EXISTS(" +
                        "select 1 from es_user u " +
                        "where  u.id = es_device_info.primary_user_id " +
                        "and u.username={0})"
                ,userName);

        //当有类型没有查询条件的时候，返回所有数据
        if(StringUtils.isNotBlank( Value)){
            wrapper.and(w->w.like(EsDeviceInfo::getRegion,Value));
        }
    }

    @Override
    public void builAlertQuery(LambdaQueryWrapper<EsAlertRecord> wrapper, String value, String username) {
        log.info("执行查询告警设备区域策略");
        wrapper.apply("EXISTS(" +
                        "select 1 from es_user u " +
                        " inner join es_device_info di on u.id = di.primary_user_id "+
                        " where di.device_code=es_alert_record.device_code "+
                        "and u.username={0} "
                ,username);

        //当有类型没有查询条件的时候，返回所有数据
        if(StringUtils.isNotBlank(value)){
            wrapper.and(w->w.apply(" di.region like {0}) " ,
                    "%"+value+"%"));
        }
    }
}
