package com.ganmou.service.mannager;

import com.ganmou.Result;
import com.ganmou.pojo.PriceStrategy;

import java.util.Map;

public interface PriceStrategyService {
    Result<Map<String, Object>> listAll();

    Result<Map<String, Object>> add(PriceStrategy strategy);

    Result<Map<String, Object>> update(PriceStrategy strategy);

    Result<Map<String, Object>> delete(Long id);

    Result<Map<String, Object>> setDefault(Long id);
}
