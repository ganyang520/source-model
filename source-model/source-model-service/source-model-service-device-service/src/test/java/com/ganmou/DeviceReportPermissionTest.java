package com.ganmou;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 诊断设备报表导出权限问题
 * 模拟 DeviceInfoController.exportDeviceReport() 中的角色检查逻辑
 */
@SpringBootTest(classes = DeviceServiceApplication.class)
@DisplayName("设备报表导出权限诊断")
public class DeviceReportPermissionTest {

    @Autowired
    private AppJwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 用户实际使用的token（从日志中提取）
     */
    private static final String ACTUAL_TOKEN =
            "eyJhbGciOiJIUzUxMiIsInppcCI6IkdaSVAifQ.H4sIAAAAAAAAAB2MUQ7DIAxD75LvIhUKC_QGO0YY-ei0qqgBadO0uy_0K_Zz7C882wYrlFhsXiKZJZM3_hbIJO9ng9aTK2jROYYJNmqwWsQY0KcFJ5CetS0fabyPXGTYo58PNvtR-KWQelF4OapVAb_rtZJmDCFZremDni583of8_QFubFBDlwAAAA.tIwxuCSbjJ1fdgadw-zX-LPzRRBEMJDC1QVIJzi-o9pfujwr2pFqoGQ8stooNDo1Z9HRjgUzbO5pYKcLoeX39g";

    @Test
    @DisplayName("诊断：逐步检查角色获取的每一步")
    void diagnoseRoleCheck() {
        System.out.println("========== 设备报表导出权限诊断 ==========");
        System.out.println();

        // Step 1: 解析JWT token
        System.out.println("--- Step 1: 解析 JWT Token ---");
        Claims claimsBody = jwtUtil.getClaimsBody(ACTUAL_TOKEN);
        if (claimsBody == null) {
            System.out.println("ERROR: JWT解析失败！token可能已过期或无效");
            return;
        }
        System.out.println("JWT 解析成功，包含以下 claims:");
        claimsBody.forEach((key, value) ->
                System.out.println("  " + key + " = " + value + " (type: " + value.getClass().getSimpleName() + ")")
        );

        // Step 2: 从JWT中获取role
        System.out.println();
        System.out.println("--- Step 2: 从 JWT claims 获取 role ---");
        String roleFromJwt = (String) claimsBody.get("role");
        System.out.println("claimsBody.get(\"role\") = " + roleFromJwt);

        // Step 3: 从Redis获取role（兼容旧token的fallback路径）
        System.out.println();
        System.out.println("--- Step 3: 从 Redis 获取 role (fallback) ---");
        String redisRoleKey = "user:role:" + ACTUAL_TOKEN;
        String roleFromRedis = (String) redisTemplate.opsForValue().get(redisRoleKey);
        System.out.println("Redis key: " + redisRoleKey);
        System.out.println("Redis value: " + roleFromRedis);

        // Step 4: 从Redis获取username
        System.out.println();
        System.out.println("--- Step 4: 从 Redis 获取 username ---");
        String redisTokenKey = "user:token:" + ACTUAL_TOKEN;
        String usernameFromRedis = (String) redisTemplate.opsForValue().get(redisTokenKey);
        System.out.println("Redis key: " + redisTokenKey);
        System.out.println("Redis value: " + usernameFromRedis);

        // Step 5: 检查 userId
        System.out.println();
        System.out.println("--- Step 5: JWT 中的 userId ---");
        Object userId = claimsBody.get("userId");
        System.out.println("userId = " + userId);

        // Step 6: 模拟控制器的完整判断逻辑
        System.out.println();
        System.out.println("--- Step 6: 模拟控制器权限判断 ---");
        String role = roleFromJwt;
        if (role == null) {
            System.out.println("JWT中无role → 尝试Redis fallback");
            role = roleFromRedis;
        }
        System.out.println("最终使用的 role = " + role);

        if (role == null) {
            System.out.println();
            System.out.println("========== 根因分析 ==========");
            System.out.println("role 为 null，原因：");
            System.out.println("  1. JWT claims 中没有 'role' 字段");
            System.out.println("     → 说明该token是由 getToken(Long id) 创建的（不含角色）");
            System.out.println("     → 而不是由 getToken(Long id, String role) 创建的");
            System.out.println("  2. Redis 中 'user:role:' + token 的值为 null");
            System.out.println("     → 可能原因A: 登录时存入的Redis缓存已过期（TTL=10分钟）");
            System.out.println("     → 可能原因B: 该token根本不是通过当前登录流程产生的");
            System.out.println();
            System.out.println("========== 解决方案 ==========");
            System.out.println("方案1（推荐）: 让用户重新登录，新token会包含role claim");
            System.out.println("方案2: 增加Redis缓存的TTL（当前只有10分钟）");
            System.out.println("方案3: 如果token中无role，回退到通过userId查数据库获取role");
        } else if (!"operator".equals(role) && !"operator_mgr".equals(role)) {
            System.out.println();
            System.out.println("========== 根因分析 ==========");
            System.out.println("role = '" + role + "'，不在允许列表 [operator, operator_mgr] 中");
            System.out.println("该用户角色是 '" + role + "'，不是运维人员");
            System.out.println();
            System.out.println("解决方案: 检查数据库中该用户的 role 字段值");
        } else {
            System.out.println();
            System.out.println("SUCCESS: role = '" + role + "'，权限检查应该通过");
            System.out.println("如果实际仍报错，请检查是否使用了不同的token");
        }
    }

    @Test
    @DisplayName("诊断：检查Redis中所有与该用户相关的key")
    void checkAllRedisKeys() {
        System.out.println("========== 扫描 Redis 中相关 key ==========");

        // 扫描 user:role: 前缀的key
        System.out.println("--- user:role:* ---");
        redisTemplate.keys("user:role:*").forEach(key -> {
            Object val = redisTemplate.opsForValue().get(key);
            System.out.println("  " + key + " = " + val);
        });

        // 扫描 user:token: 前缀的key
        System.out.println("--- user:token:* ---");
        redisTemplate.keys("user:token:*").forEach(key -> {
            Object val = redisTemplate.opsForValue().get(key);
            System.out.println("  " + key + " = " + val);
        });
    }
}
