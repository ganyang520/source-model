package com.ganmou.Controller;

import com.ganmou.Result;
import com.ganmou.pojo.ChargeStrategy;
import com.ganmou.service.mannager.ChargeStrategyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/chargeStrategy")
@Slf4j
public class ChargeStrategyController {

    @Autowired
    private ChargeStrategyService chargeStrategyService;

    @GetMapping("/listAll")
    public Result<Map<String, Object>> listAll() {
        return chargeStrategyService.listAll();
    }

    @PostMapping("/add")
    public Result<Map<String, Object>> add(@RequestBody ChargeStrategy strategy) {
        return chargeStrategyService.add(strategy);
    }

    @PutMapping("/update")
    public Result<Map<String, Object>> update(@RequestBody ChargeStrategy strategy) {
        return chargeStrategyService.update(strategy);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Map<String, Object>> delete(@PathVariable Long id) {
        return chargeStrategyService.delete(id);
    }
}
