package com.example.backer.controller;

import com.github.pagehelper.PageInfo;
import com.example.backer.commom.Result;
import com.example.backer.entity.Account;
import com.example.backer.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @version 1.0
 * {@code @description:}
 */
@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping("/account")
@Tag(name = "用户管理", description = "用户管理接口")
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/updatePassword")
    public Result<Void> updatePassword(@RequestBody Map<String, Object> params) {
        Integer accountId = (Integer) params.get("accountId");
        String oldPassword = (String) params.get("oldPassword");
        String newPassword = (String) params.get("newPassword");

        String message = accountService.updatePassword(accountId, oldPassword, newPassword);
        if (message == null) {
            System.out.println("密码更新成功");
            return Result.success();
        } else {
            return Result.fail(400, message);
        }
    }


    @PostMapping("/uploadAvatar")
    public Result<String> uploadAvatar(@RequestParam Integer accountId, @RequestParam MultipartFile file) {
        String avatarUrl = accountService.uploadAvatar(accountId, file);
        System.out.println("头像上传成功，URL: " + avatarUrl);
        return Result.success("头像上传成功", avatarUrl);
    }
}
