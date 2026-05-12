package com.ganmou.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ganmou.pojo.EsDeviceInfo;
import com.ganmou.vo.AlertSummaryVO;
import com.ganmou.vo.AlertTypeDistributionVO;
import com.ganmou.vo.DeviceReportVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface EsDeviceMapper extends BaseMapper<EsDeviceInfo> {
    //获取告警汇总
    AlertSummaryVO getAlertSummary(String username);

    //获取告警类型分布情况
    List<AlertTypeDistributionVO> getAlertTypeDistribution(String username);

    List<DeviceReportVO> getDeviceReport(String username);

}
