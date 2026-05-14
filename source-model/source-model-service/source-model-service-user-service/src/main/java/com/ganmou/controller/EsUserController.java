package com.ganmou.controller;

import com.ganmou.Result;
import com.ganmou.pojo.EsUser;
import com.ganmou.service.EsUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class EsUserController {



    private final EsUserService esUserService;

    public EsUserController(EsUserService esUserService){
        this.esUserService = esUserService;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> getOne(@RequestBody EsUser user) {
        return esUserService.getOne(user);
    }
}
