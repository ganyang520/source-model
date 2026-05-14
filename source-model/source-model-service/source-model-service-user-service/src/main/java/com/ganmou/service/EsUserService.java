package com.ganmou.service;

import com.ganmou.Result;
import com.ganmou.dto.DeviceSearchDto;
import com.ganmou.pojo.EsUser;

import java.util.Map;

public interface EsUserService {
    Result<Map<String, Object>> getOne(EsUser user);



}
