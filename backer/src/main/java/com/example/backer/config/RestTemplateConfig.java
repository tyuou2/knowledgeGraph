package com.example.backer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
/**
 * RestTemplate配置类
 *
 * 该配置类负责配置Spring的RestTemplate组件，用于进行HTTP客户端调用。
 * 通过@Configuration注解标识为Spring配置类，提供RestTemplate的Bean定义。
 * RestTemplate主要用于调用外部REST API服务，如AI模型接口、第三方服务等。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Configuration
public class RestTemplateConfig {
    /**
     * 配置RestTemplate Bean
     *
     * 创建并配置RestTemplate实例，用于执行HTTP请求操作。
     * RestTemplate是Spring提供的同步HTTP客户端工具，支持GET、POST、PUT、DELETE等HTTP方法。
     * 该Bean可以在其他服务类中通过依赖注入使用，实现与外部API的通信。
     *
     * @return RestTemplate 配置好的HTTP客户端实例
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}