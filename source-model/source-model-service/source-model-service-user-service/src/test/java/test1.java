import com.ganmou.UserServiceApplication;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = UserServiceApplication.class)
public class test1 {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private RedisConnectionFactory factory;

    @Test
    public void testRedisConfig() {
        // 初始化连接信息变量
        String host = "192.168.169.187";
        int port = 6379; // 默认端口
        int database = 0; // 默认库

        // 适配Lettuce客户端（绝大多数Spring Boot项目用这个）
        if (factory instanceof LettuceConnectionFactory) {
            LettuceConnectionFactory lettuceFactory = (LettuceConnectionFactory) factory;
            host = lettuceFactory.getHostName(); // 低版本Lettuce有这个方法
            port = lettuceFactory.getPort();
            database = lettuceFactory.getDatabase();
        }

        // 打印最终结果（核心：确认库编号，地址是辅助）
        System.out.println("配置的Redis库编号：" + database);
        System.out.println("Redis连接地址：" + host + ":" + port);
    }

    @Test
    public void test1(){
        String token = "eyJhbGciOiJIUzUxMiIsInppcCI6IkdaSVAifQ.H4sIAAAAAAAAAB2MWQrDMAxE76LvGLzFS27QY9ixAikNMZENLaV3r5y_mTfLF55thwW2JCWuWokYbBE22Cyy1lFsIdvkONPZwAR7arAo790cZ2_UBNQzr-lDDY-REw179mtFcZwFXwxTLwxvl2plgO96v3gZnQmOZ1zgs054PYb8_QFnFfrglwAAAA.QptllVZbrecGGwFMIITxq52HPECPJjjoyjh9h-0U8y2SR69JxeZspMva-RQ5bRcjfPkC9Mv46WNZ2l0Z03gUnQ";
        String o = (String)redisTemplate.opsForValue().get("user:token:" + token);
        System.out.println("用户名"+o);
    }
}
