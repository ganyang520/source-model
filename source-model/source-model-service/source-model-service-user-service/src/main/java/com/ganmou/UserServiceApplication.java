package com.ganmou;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

@SpringBootApplication
@MapperScan("com.ganmou.**.mapper")
@EnableFeignClients(basePackages = "com.ganmou.feign")
@EnableDiscoveryClient
public class UserServiceApplication
{
    public static void main(String[] args) {
       SpringApplication.run(UserServiceApplication.class, args);
    }
}
