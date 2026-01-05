package com.example.backer.service;

import com.github.pagehelper.PageInfo;
import com.example.backer.entity.Account;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author tyuou2
 * @version 1.0
 * {@code @description:}
 * @since 2025
 */
public interface AccountService {

    /**
     * 根据用户id查询用户
     */
    Account getAccountById(Integer accountId);



    /**
     * 修改用户（用户id不变）
     */
    boolean updateAccount(Account account);


    //下面是登录注册新增
    /**
     *
     */
    Account findAccountByAccountNumberOrEmail(String text);


    String  registerAccount(String accountNumber,String username, String password, String email);

    String registerEmailVerifyCode(String type, String email, String ip);

    String resetPassword(String email, String code, String newPassword);



    String updatePassword(Integer accountId, String oldPassword, String newPassword);

    /**
     * 上传用户头像
     *
     * @param accountId 用户ID
     * @param file 用户上传的头像文件
     * @return 上传成功后的头像URL
     */
    String uploadAvatar(Integer accountId, MultipartFile file);
}
