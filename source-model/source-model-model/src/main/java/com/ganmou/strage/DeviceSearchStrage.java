package com.ganmou.strage;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ganmou.enums.SearchType;
import com.ganmou.pojo.EsAlertRecord;
import com.ganmou.pojo.EsDeviceInfo;

public interface DeviceSearchStrage {

    boolean surpport(SearchType type);
    void buildQuery(LambdaQueryWrapper<EsDeviceInfo> wrapper, String Value, String userName);
    void builAlertQuery(LambdaQueryWrapper<EsAlertRecord>wrapper,String value,String username);
}
