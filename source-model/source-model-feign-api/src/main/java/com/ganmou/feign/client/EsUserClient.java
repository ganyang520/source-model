package com.ganmou.feign.client;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "user-service")
public interface EsUserClient {
}
