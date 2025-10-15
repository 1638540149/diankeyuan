package com.consumer.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static com.consumer.utils.RedisConstants.*;

/**
 * @Title: IdWorker
 * @Author 王禹
 * @Package com.consumer.utils
 * @Date 2025/2/19 10:58
 * @description:
 */
@Component
public class IdWorker {
    /**
     * 开始时间戳
     */
    private static final long BEGIN_TIMESTAMP = 1640995200L;

    /**
     * 序列号位数
     */
    private static final int COUNT_BITS = 32;

    private StringRedisTemplate stringRedisTemplate;

    public IdWorker(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public long nextId(String keyPrefix){
        // 1. 生成时间戳
        LocalDateTime now = LocalDateTime.now();
        long nowSecond = now.toEpochSecond(ZoneOffset.UTC);
        long timestamp = nowSecond - BEGIN_TIMESTAMP;

        // 2.生成序列号
        // 2.1 获取当前日期，精确到天 后续可以用yyyyMMdd yyyyMM:dd yyyy:MM:dd
        String date = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        // 2.2 自增长
        long count = stringRedisTemplate.opsForValue().increment( keyPrefix  + date);

        // 3. 拼接(位运算)并返回
        // 时间戳向左移动32位 剩下的32位用0补充，然后再拿count补充即可(或运算)
        return timestamp << COUNT_BITS | count;
    }

}
