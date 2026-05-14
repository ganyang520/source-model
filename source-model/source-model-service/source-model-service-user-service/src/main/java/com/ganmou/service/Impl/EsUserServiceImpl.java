package com.ganmou.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ganmou.AppJwtUtil;
import com.ganmou.Result;
import com.ganmou.enums.ResultCode;
import com.ganmou.feign.client.EsDeviceClient;
import com.ganmou.mapper.EsUserMapper;
import com.ganmou.pojo.EsUser;
import com.ganmou.service.EsUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class EsUserServiceImpl implements EsUserService {

    @Autowired
    private AppJwtUtil jwtUtil;

    @Autowired
    private EsDeviceClient esDeviceClient;

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Autowired
    private EsUserMapper esUserMapper;


    private static final String DEVICE_CACHE_KEY_PREFIX = "device:baseinfo:user:";

    //缓存用户token
    private static final String USER_CACHE_KEY_PREFIX = "user:token:";
    // 缓存与JWT过期时间一致（1天），确保Redis兜底在token有效期内可用
    private static final long CACHE_EXPIRE_MINUTES = 1440;
    @Override
    public Result<Map<String, Object>> getOne(EsUser user) {
        //先判断是否有未输入的值
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error(ResultCode.BAD_REQUEST, "用户名和密码不能为空");
        }

        //获取用户
        EsUser esUser =esUserMapper.selectOne(new LambdaQueryWrapper<EsUser>()
                .eq(EsUser::getUsername,user.getUsername())
                .eq(EsUser::getPassword,user.getPassword())
                .eq(EsUser::getRole,user.getRole())
        );

        if(esUser!=null){
            //生成token
            String token = jwtUtil.getToken(esUser.getId());
            Map<String, Object> data=new HashMap<>();
            data.put("token",token);
            data.put("username",esUser.getUsername());
            data.put("nickName",esUser.getNickname());


            //缓存用户token,值为username
            redisTemplate.opsForValue().set(
                    USER_CACHE_KEY_PREFIX+token,
                    esUser.getUsername(),
                    CACHE_EXPIRE_MINUTES,
                    TimeUnit.MINUTES
            );


            String cacheKey = DEVICE_CACHE_KEY_PREFIX + esUser.getUsername();
            //获取设备信息
            Result<Map<String,Object>> list=null;
            Map<String,Object> deviceData=null;

            deviceData=(Map<String,Object>)redisTemplate.opsForValue().get(cacheKey);
            //判断缓存中是否有设备信息
            if(deviceData!=null){
                log.info("查询缓存中的设备信息");
                data.put("DeviceBaseInfo",deviceData);
                return Result.success(data);
            }
            else{
                //如果缓存为空，进行健壮性
                try{
                    list = esDeviceClient.getDeviceBaseInfo(esUser.getId());
                    //以用户名的唯一性作为缓存的key,并设置过期时间
                    redisTemplate.opsForValue().set(cacheKey,list.getData(),CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
                    System.err.println(redisTemplate.opsForValue().get(cacheKey)+"存了吗");
                    if(list.getCode().equals(ResultCode.SUCCESS.getCode())){

                        data.put("DeviceBaseInfo",list.getData());
                        return Result.success(data);
                    }
                    else{
                        return Result.error(ResultCode.DEVICE_NOT_FOUND);
                    }

                }
                catch (Exception e){
                    //如果远程调用失败,继续登录
                    deviceData=null;
                    data.put("DeviceBaseInfo",deviceData);
                    return Result.success(data);

                }

            }

        }
        //用户不存在
        else{
            return Result.error(ResultCode.USER_NOT_EXIST);
        }
    }


}
