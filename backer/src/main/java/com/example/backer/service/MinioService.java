package com.example.backer.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * @author tyuou
 * @version 1.0
 * {@code @description:}
 */
public interface MinioService {

    String uploadImage(MultipartFile file);

    String uploadImage(String filename, byte[] data, String contentType);

    String getFileUrl(String fileName);

    String getPresignedUrl(String objectName);
}
