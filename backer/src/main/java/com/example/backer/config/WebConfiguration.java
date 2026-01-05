package com.example.backer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
/**
 * Web应用程序配置类
 *
 * 该配置类负责配置Web应用程序相关的通用组件，主要包括密码加密器等安全相关的Bean定义。
 * 通过@Configuration注解标识为Spring配置类，提供Web应用运行时所需的基础组件。
 * 配置的组件主要用于用户认证、密码安全处理等核心功能。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Configuration
public class WebConfiguration {
    /**
     * 配置BCrypt密码加密器
     *
     * 创建并配置BCryptPasswordEncoder实例，用于用户密码的加密和验证。
     * BCrypt是一种安全的哈希算法，具有自适应性和盐值机制，能够有效防止彩虹表攻击。
     * 该加密器主要用于用户注册时的密码加密和登录时的密码验证。
     *
     * @return BCryptPasswordEncoder 配置好的密码加密器实例
     */
    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
