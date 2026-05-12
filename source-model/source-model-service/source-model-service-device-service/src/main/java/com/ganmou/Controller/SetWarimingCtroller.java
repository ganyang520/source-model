package com.ganmou.Controller;


import com.ganmou.service.alert.DeviceDataSimulator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("setwarming")
public class SetWarimingCtroller {


    @Autowired
    private  DeviceDataSimulator simulator;

    @GetMapping("warming/{code}")
    public void setwarming(@PathVariable("code") String code){
            simulator.startWarming(code,30);
            log.warn("设备已开启告警,设置为{}", code );
    }

}
