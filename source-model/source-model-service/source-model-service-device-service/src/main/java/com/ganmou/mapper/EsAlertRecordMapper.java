package com.ganmou.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ganmou.pojo.EsAlertRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Mapper
public interface EsAlertRecordMapper extends BaseMapper<EsAlertRecord> {


   List<EsAlertRecord> getAllAlertRecord(@Param("userId") Integer userId);

}
