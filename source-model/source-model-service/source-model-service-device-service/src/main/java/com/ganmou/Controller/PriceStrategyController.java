package com.ganmou.Controller;

import com.ganmou.Result;
import com.ganmou.pojo.PriceStrategy;
import com.ganmou.service.mannager.PriceStrategyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/priceStrategy")
@Slf4j
public class PriceStrategyController {

    @Autowired
    private PriceStrategyService priceStrategyService;

    @GetMapping("/listAll")
    public Result<Map<String, Object>> listAll() {
        return priceStrategyService.listAll();
    }

    @PostMapping("/add")
    public Result<Map<String, Object>> add(@RequestBody PriceStrategy strategy) {
        return priceStrategyService.add(strategy);
    }

    @PutMapping("/update")
    public Result<Map<String, Object>> update(@RequestBody PriceStrategy strategy) {
        return priceStrategyService.update(strategy);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Map<String, Object>> delete(@PathVariable Long id) {
        return priceStrategyService.delete(id);
    }

    @PutMapping("/setDefault/{id}")
    public Result<Map<String, Object>> setDefault(@PathVariable Long id) {
        return priceStrategyService.setDefault(id);
    }
}
