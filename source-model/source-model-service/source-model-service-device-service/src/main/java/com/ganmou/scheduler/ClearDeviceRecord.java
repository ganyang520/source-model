package com.ganmou.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ganmou.mapper.EsAlertRecordMapper;
import com.ganmou.pojo.EsAlertRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(propagation = Propagation.REQUIRED)
@Slf4j
public class ClearDeviceRecord {

    @Autowired
    private EsAlertRecordMapper alertRecordMapper;

    //7天后执行
    @Scheduled(fixedRate = 1000 * 60 * 60 * 24*7)
    public void clear() {
        //
        log.info("开始清理设备记录");
        QueryWrapper<EsAlertRecord> wrapper = new QueryWrapper<>();
        int delete = alertRecordMapper.delete(wrapper);
        log.info("清理设备记录完成，删除了{}条数据", delete);
    }
}
