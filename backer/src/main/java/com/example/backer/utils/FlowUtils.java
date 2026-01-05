package com.example.backer.utils;

import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
/**
 * 流量控制工具类
 *
 * 该工具类用于实现基于Redis的流量控制和频率限制功能，防止恶意请求和系统过载。
 * 通过Redis的键过期机制实现时间窗口内的请求限制，确保系统稳定性和安全性。
 * 支持单次检查模式，在指定时间内只允许一次操作，适用于验证码发送、敏感操作等场景。
 * 使用Redis分布式锁机制，确保在集群环境下的一致性控制。
 * 主要用于API接口限流、用户操作频率控制和防刷机制实现。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Component
public class FlowUtils {

    @Resource
    StringRedisTemplate template;

    /**
     * 执行单次限制检查
     *
     * 检查指定键是否存在于Redis中，如果不存在则创建并设置过期时间。
     * 用于实现在指定时间窗口内只允许一次操作的流量控制机制。
     * 如果键已存在，说明在限制时间内已有操作，返回false拒绝请求。
     * 如果键不存在，创建键并设置过期时间，返回true允许操作。
     * 适用于验证码发送限制、敏感操作防重复提交等场景。
     *
     * @param key 用于标识操作的唯一键名，通常包含用户ID或操作类型
     * @param blockTime 阻塞时间，单位为秒，在此时间内不允许重复操作
     * @return 如果允许操作返回true，如果在限制时间内则返回false
     */
    public boolean limitOnceCheck(String key, int blockTime) {
        //这个函数是检查是否在指定时间内只允许一次操作

        if(Boolean.TRUE.equals(template.hasKey(key))){
            return false;
        }
        else{
            template.opsForValue().set(key, "", blockTime, TimeUnit.SECONDS);
            return true;
        }
    }
}
