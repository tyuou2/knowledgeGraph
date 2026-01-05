package com.example.backer.controller;

import com.example.backer.commom.Result;
import com.example.backer.service.MinioService;
import com.example.backer.utils.DoubaoAIClient;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/AI")
@Tag(name = "AI", description = "AI")
public class AIController {
    @Autowired
    DoubaoAIClient doubaoAIClient;

    @GetMapping("/queryText")
    public Result<String> queryText(@RequestParam String text) {
        try {
            System.out.println("收到文本请求: " + text);
            String response = doubaoAIClient.sendTextRequest(text);
            System.out.println("AI文本回复: " + response);
            return Result.success("AI文本请求成功", response);
        } catch (Exception e) {
            System.out.println("AI文本请求失败: " + e.getMessage());
            return Result.fail(500, "AI文本请求失败: " + e.getMessage());
        }
    }

    @Autowired
    MinioService minioService;

    @GetMapping("/queryImageAndText")
    public Result<String> queryImageAndText(@RequestParam MultipartFile file, @RequestParam String text) {
        try {
            String imageUrl = minioService.uploadImage(file);
            System.out.println("图片上传成功，URL: " + imageUrl);
            String combinedInput = "图片URL: " + imageUrl + " 文本: " + text;
            System.out.println("收到图文请求: " + combinedInput);
            String response = doubaoAIClient.sendTextRequest(combinedInput);
            System.out.println("AI图文回复: " + response);
            return Result.success("AI图文请求成功", response);
        } catch (Exception e) {
            System.out.println("AI图文请求失败: " + e.getMessage());
            return Result.fail(500, "AI图文请求失败: " + e.getMessage());
        }
    }

}
