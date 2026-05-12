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

//查询全部
@Component
@Slf4j
public class DeviceAllSearchStrage implements DeviceSearchStrage {
    @Override
    public boolean surpport(SearchType type) {
        System.err.println(SearchType.All.equals(type)+","+type);
        return SearchType.All.equals(type);
    }

    @Override
    public void buildQuery(LambdaQueryWrapper<EsDeviceInfo> wrapper, String Value, String userName) {
        log.info("执行搜索全部策略");
        wrapper.apply("EXISTS(" +
                        "select 1 from es_user u " +
                        "where  u.id = es_device_info.primary_user_id " +
                        "and u.username={0}) "
                ,userName);

        //当有类型没有查询条件的时候，返回所有数据
        if(StringUtils.isNotBlank(Value)){
            wrapper.and(w->w.like(EsDeviceInfo::getDeviceName,Value)
                    .or()
                    .like(EsDeviceInfo::getDeviceCode,Value)
                    .or()
                    .like(EsDeviceInfo::getRegion,Value)
            );
        }
    }

    @Override
    public void builAlertQuery(LambdaQueryWrapper<EsAlertRecord> wrapper, String value, String username) {
        log.info("执行搜索告警设备全部策略");
        wrapper.apply("EXISTS(" +
                        " select 1 from es_user u " +
                " inner join es_device_info ei on u.id = ei.primary_user_id "+
                        " where es_alert_record.device_code=ei.device_code  and u.username={0}  "
                ,username);

        //当有类型没有查询条件的时候，返回所有数据,判断输入框是否为空
        if(StringUtils.isNotBlank(value)){
            wrapper.and(w->w.apply(
                    "ei.device_name LIKE {0} " +
                            "OR es_alert_record.device_code LIKE {0} " +
                            "OR ei.region LIKE {0})",
                    "%" + value + "%"
                    )
            );
        }
    }
}
