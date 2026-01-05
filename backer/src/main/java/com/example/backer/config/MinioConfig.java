// MinioConfig.java
package com.example.backer.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * MinIO对象存储配置类
 *
 * 该配置类负责创建和管理MinIO客户端Bean，用于文件存储操作。
 * 通过读取配置文件中的连接参数，自动配置MinIO客户端实例。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Configuration
public class MinioConfig {
    /** MinIO服务器端点地址 */
    @Value("${minio.endpoint}")
    private String endpoint;
    /** MinIO访问密钥 */
    @Value("${minio.accessKey}")
    private String accessKey;
    /** MinIO秘密密钥 */
    @Value("${minio.secretKey}")
    private String secretKey;
    /**
     * 创建并配置MinioClient Bean
     *
     * 使用Builder模式构建MinIO对象存储客户端实例：
     * 1. 设置MinIO服务器端点地址
     * 2. 配置访问认证凭证(accessKey和secretKey)
     * 3. 构建并返回可用的MinioClient实例
     *
     * 函数说明：
     * MinioClient.builder()：使用建造者模式创建客户端
     * .endpoint(endpoint)：设置MinIO服务器的端点地址
     * .credentials(accessKey, secretKey)：设置访问密钥和秘密密钥
     * .build()：构建并返回MinioClient实例
     *
     * @return MinioClient 配置完成的MinIO客户端实例
     * @throws IllegalArgumentException 当配置参数无效时抛出异常
     */
    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}