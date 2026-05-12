package com.ganmou.service.mannager;

import com.ganmou.Result;
import com.ganmou.pojo.ChargeStrategy;

import java.util.Map;

public interface ChargeStrategyService {
    Result<Map<String, Object>> listAll();

    Result<Map<String, Object>> add(ChargeStrategy strategy);

    Result<Map<String, Object>> update(ChargeStrategy strategy);

    Result<Map<String, Object>> delete(Long id);
}
