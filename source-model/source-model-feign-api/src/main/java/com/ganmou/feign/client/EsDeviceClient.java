package com.ganmou.feign.client;

import com.ganmou.Result;
import com.ganmou.feign.fallback.EsDeviceFallBack;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "device-service",fallback = EsDeviceFallBack.class)
public interface EsDeviceClient {

    @GetMapping("device/getbaseinfo/{id}")
    Result<Map<String, Object>> getDeviceBaseInfo(@PathVariable("id") Long id);
}
