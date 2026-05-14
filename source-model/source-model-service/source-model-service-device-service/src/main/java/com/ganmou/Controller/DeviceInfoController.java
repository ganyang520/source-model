package com.ganmou.Controller;

import cn.hutool.jwt.JWTUtil;
import com.ganmou.AppJwtUtil;
import com.ganmou.Result;
import com.ganmou.dto.DeviceSearchDto;
import com.ganmou.pojo.DeviceRealtime;
import com.ganmou.service.EsDeviceService;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/device")
@Slf4j
public class DeviceInfoController {

    @Autowired
    EsDeviceService esDeviceService;

    @Autowired
    AppJwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @GetMapping("getbaseinfo/{id}")
    public Result<Map<String,Object>> getBaseInfo(@PathVariable("id")Integer id){
        return esDeviceService.getDeviceBaseInfo(id);
    }


    @GetMapping("searchinfo")
    public Result<Map<String,Object>>searchInfo(DeviceSearchDto deviceSearchDto){
        System.out.println(deviceSearchDto.toString());
        return esDeviceService.getDeviceList(deviceSearchDto);
    }

    @GetMapping("devicerealtime/{devicecode}")
    public Result<Map<String,Object>>getDeviceRealtime(@PathVariable("devicecode")String devicecode){
        DeviceRealtime deviceRealtime = new DeviceRealtime();
       log.info("获取实时数据");
        deviceRealtime.setDeviceCode(devicecode);
        return esDeviceService.getDeviceRealTime(deviceRealtime);
    }

    @PutMapping("devicerealtime/adjuststatus")
    public Result<Map<String,Object>>adjustDeviceStatus(@RequestBody DeviceRealtime deviceRealtime){
        System.out.println("adjusts:devicecode:"+deviceRealtime);
        return esDeviceService.adjustDeviceStatus(deviceRealtime);
    }


    @GetMapping("deviceReport")
    public void exportDeviceReport(HttpServletResponse response,@RequestParam String token){
        Claims claimsBody = jwtUtil.getClaimsBody(token);
        if (claimsBody == null) {
            throw new RuntimeException("无权限：token已过期，请重新登录后重试");
        }
        log.info("获取设备报表，userid: {}", claimsBody.get("userId"));
        //获取redis中的用户名
        String username = (String) redisTemplate.opsForValue().get("user:token:"+token);
        try {
            esDeviceService.exportWeeklyReport_sheet(response, username);
        } catch (IOException e) {
            log.error("导出失败", e);
            // 可以设置错误状态码，但 response 可能已经提交，简单处理则抛出运行时异常
            throw new RuntimeException("导出报表失败", e);
        }
    }

}
