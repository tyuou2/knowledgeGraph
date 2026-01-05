package com.example.backer.service.impl;

import com.example.backer.service.MinioService;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * MinIO对象存储服务实现类
 *
 * 该实现类提供完整的文件存储和管理功能，包括图像上传、URL生成、预签名访问和文件管理等核心业务逻辑。
 * 集成MinIO分布式对象存储系统，提供高性能、高可用的文件存储服务。
 * 支持多种文件上传方式，包括直接文件上传和字节数组上传，满足不同业务场景需求。
 * 提供安全的文件访问机制，通过预签名URL实现临时访问权限控制。
 * 自动生成唯一文件名，避免文件名冲突和覆盖问题。
 * 支持多种内容类型的文件存储，特别优化了图像文件的处理。
 * 提供灵活的URL生成策略，支持不同的文件访问模式。
 * 主要用于检测图像存储、结果图像管理、用户文件上传和训练数据管理等业务场景。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Slf4j
@Service
public class MinioServiceImpl implements MinioService {
    private final MinioClient minioClient;

    @Value("${minio.bucket.name}")
    private String bucketName;

    @Value("${minio.endpoint}")
    private String endpoint;

    /**
     * 构造函数
     *
     * 初始化MinIO服务，注入配置好的MinIO客户端。
     * 通过依赖注入获取预配置的客户端实例，确保连接的稳定性。
     *
     * @param minioClient 预配置的MinIO客户端实例
     */
    public MinioServiceImpl(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    /**
     * 上传图像文件
     *
     * 将Spring MultipartFile格式的图像文件上传到MinIO存储桶。
     * 自动生成唯一的文件名，避免文件名冲突和数据覆盖。
     * 保留原始文件名信息，便于文件识别和管理。
     * 自动设置正确的内容类型，确保文件的正确存储和访问。
     * 上传完成后返回文件的访问URL，供后续业务使用。
     *
     * @param file 要上传的图像文件，包含文件内容和元数据
     * @return 上传成功后的文件访问URL
     * @throws RuntimeException 当文件上传失败时抛出，包含详细错误信息
     */
    @Override
    public String uploadImage(MultipartFile file) {
        try {
            String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            return getFileUrl(fileName);
        } catch (Exception e) {
            log.error("图片上传失败", e);
            throw new RuntimeException("图片上传失败");
        }
    }

    /**
     * 上传字节数组图像
     *
     * 将字节数组格式的图像数据上传到MinIO存储桶。
     * 适用于AI检测结果图像、处理后的图像等二进制数据上传。
     * 支持自定义文件名和内容类型，提供灵活的上传配置。
     * 自动处理字节流的转换和上传，简化业务代码的复杂度。
     * 返回标准的文件访问URL，保持接口的一致性。
     *
     * @param filename 指定的文件名，通常包含扩展名
     * @param data 图像的字节数组数据
     * @param contentType 文件的MIME类型，如"image/jpeg"、"image/png"等
     * @return 上传成功后的文件访问URL
     * @throws RuntimeException 当字节数组上传失败时抛出
     */
    @Override
    public String uploadImage(String filename, byte[] data, String contentType) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(filename)
                    .stream(new ByteArrayInputStream(data), data.length, -1)
                    .contentType(contentType)
                    .build());

            return getFileUrl(filename);
        } catch (Exception e) {
            log.error("图片上传失败", e);
            throw new RuntimeException("图片上传失败");
        }
    }

    /**
     * 获取文件访问URL
     *
     * 根据文件名生成可访问的文件URL地址。
     * 优先尝试生成预签名URL，提供临时访问权限。
     * 当预签名URL生成失败时，降级到API代理访问方式。
     * 确保返回的URL格式正确且可用于前端访问。
     * 支持不同的URL生成策略，适应不同的部署环境。
     *
     * @param fileName 存储在MinIO中的文件名
     * @return 可访问的文件URL，支持HTTP访问
     */
    @Override
    public String getFileUrl(String fileName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .method(Method.GET)
                            .expiry(7, TimeUnit.DAYS)
                            .build()
            );
        } catch (Exception e) {
            log.error("获取预签名URL失败", e);
            // 使用 API 端口
            return String.format("http://127.0.0.1:9005/%s/%s", bucketName, fileName);
        }
    }

    /**
     * 获取预签名访问URL
     *
     * 生成具有时间限制的预签名URL，提供临时文件访问权限。
     * 设置7天的访问有效期，平衡安全性和用户体验。
     * 支持GET方法访问，适用于文件下载和浏览场景。
     * 当预签名生成失败时，自动降级到API代理访问模式。
     * 确保在各种网络环境下都能提供稳定的文件访问能力。
     *
     * @param objectName MinIO存储桶中的对象名称
     * @return 预签名的访问URL，有效期7天；失败时返回API代理路径
     */

    @Override
    public String getPresignedUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .method(Method.GET)
                            .expiry(7, TimeUnit.DAYS)
                            .build()
            );
        } catch (Exception e) {
            log.error("获取预签名URL失败", e);
            // 确保返回的是正确格式的API路径
            return "/api/files/" + objectName;
        }
    }
}