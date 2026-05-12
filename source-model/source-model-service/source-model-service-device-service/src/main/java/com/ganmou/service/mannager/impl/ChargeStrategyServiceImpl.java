package com.ganmou.service.mannager.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ganmou.Result;
import com.ganmou.enums.ResultCode;
import com.ganmou.mapper.ChargeStrategyMapper;
import com.ganmou.pojo.ChargeStrategy;
import com.ganmou.service.mannager.ChargeStrategyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Slf4j
@Transactional(propagation = Propagation.REQUIRED)
public class ChargeStrategyServiceImpl implements ChargeStrategyService {

    @Autowired
    private ChargeStrategyMapper chargeStrategyMapper;

    @Override
    public Result<Map<String, Object>> listAll() {
        List<ChargeStrategy> list = chargeStrategyMapper.selectList(
                new LambdaQueryWrapper<ChargeStrategy>()
                        .orderByAsc(ChargeStrategy::getChargeStart)
        );
        Map<String, Object> data = new HashMap<>();
        data.put("strategyList", list);
        return Result.success(data);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> add(ChargeStrategy strategy) {
        strategy.setCreateTime(new Date());
        strategy.setUpdateTime(new Date());
        chargeStrategyMapper.insert(strategy);
        Map<String, Object> data = new HashMap<>();
        data.put("id", strategy.getId());
        return Result.success(data);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> update(ChargeStrategy strategy) {
        ChargeStrategy existing = chargeStrategyMapper.selectById(strategy.getId());
        if (existing == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        strategy.setUpdateTime(new Date());
        chargeStrategyMapper.updateById(strategy);
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> delete(Long id) {
        int rows = chargeStrategyMapper.deleteById(id);
        if (rows > 0) {
            return Result.success();
        }
        return Result.error(ResultCode.NOT_FOUND);
    }
}
