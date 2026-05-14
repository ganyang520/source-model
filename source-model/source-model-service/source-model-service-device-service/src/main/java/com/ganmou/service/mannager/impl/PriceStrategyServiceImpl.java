package com.ganmou.service.mannager.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ganmou.Result;
import com.ganmou.enums.ResultCode;
import com.ganmou.pojo.PriceStrategy;
import com.ganmou.mapper.PriceStrategyMapper;
import com.ganmou.service.mannager.PriceStrategyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Slf4j
@Transactional(propagation = Propagation.REQUIRED)
public class PriceStrategyServiceImpl implements PriceStrategyService {

    @Autowired
    private PriceStrategyMapper priceStrategyMapper;


    //获取所有电价策略
    @Override
    public Result<Map<String, Object>> listAll() {
        List<PriceStrategy> list = priceStrategyMapper.selectList(
                new LambdaQueryWrapper<PriceStrategy>()
                        .orderByAsc(PriceStrategy::getStartTime)
        );
        Map<String, Object> data = new HashMap<>();
        data.put("strategyList", list);
        return Result.success(data);
    }


    //添加电价策略
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> add(PriceStrategy strategy) {
        strategy.setCreateTime(new Date());
        strategy.setUpdateTime(new Date());
        if (strategy.getIsDefault() == null) {
            strategy.setIsDefault(0);
        }
        priceStrategyMapper.insert(strategy);
        Map<String, Object> data = new HashMap<>();
        data.put("id", strategy.getId());
        return Result.success(data);
    }

    //修改电价策略
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> update(PriceStrategy strategy) {
        PriceStrategy existing = priceStrategyMapper.selectById(strategy.getId());
        if (existing == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        strategy.setUpdateTime(new Date());
        priceStrategyMapper.updateById(strategy);
        return Result.success();
    }

    //删除电价策略
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> delete(Long id) {
        int rows = priceStrategyMapper.deleteById(id);
        if (rows > 0) {
            return Result.success();
        }
        return Result.error(ResultCode.NOT_FOUND);
    }


    //设置电价策略为默认
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> setDefault(Long id) {
        PriceStrategy strategy = priceStrategyMapper.selectById(id);
        if (strategy == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        priceStrategyMapper.update(null,
                new LambdaUpdateWrapper<PriceStrategy>()
                        .set(PriceStrategy::getIsDefault, 0)
                        .eq(PriceStrategy::getIsDefault, 1)
        );
        strategy.setIsDefault(1);
        strategy.setUpdateTime(new Date());
        priceStrategyMapper.updateById(strategy);
        return Result.success();
    }
}
