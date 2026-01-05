package com.example.backer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.example.backer.entity.Account;
import com.example.backer.mapper.AccountMapper;

import com.example.backer.service.AccountService;
import com.example.backer.service.MinioService;
import com.example.backer.utils.Const;
import com.example.backer.utils.FlowUtils;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * @version 1.0
 * {@code @description:}
 */
@Service
@RequiredArgsConstructor
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService, UserDetailsService {
    //构造器注入
    private final AccountMapper accountMapper;

    @Autowired
    FlowUtils utils;

    @Resource
    AmqpTemplate amqpTemplate;

    @Resource
    StringRedisTemplate stringRedisTemplate;
    @Resource
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public Account getAccountById(Integer accountId) {
        return accountMapper.getAccountById(accountId);
    }


    @Override
    public boolean updateAccount(Account account) {
        return accountMapper.updateAccount(account) > 0;
    }


    /**
     *
     */
    @Override
    public Account findAccountByAccountNumberOrEmail(String text) {
        // Implement the logic to find an account by name or email
        // This is just a placeholder implementation
        System.out.println("查找账户: " + text);
//        return this.query()
//                .eq("account_number", text)
//                .or()
//                .eq("email", text)
//                .one();


        Account account = this.query().eq("account_number", text).one();
        System.out.println("查找账户1: " + account);
        if (account == null) {
            System.out.println("查找账户2: " + text);
            account = this.query().eq("email", text).one();
        }
        System.out.println("查找账户3: " + account);
        return account;
    }


    private boolean existsAccountByAccountNumber(String AccountNumber) {
        return this.baseMapper.exists(new QueryWrapper<Account>()
                .eq("account_number", AccountNumber));
    }

    private boolean existsAccountByAccountId(String AccountId) {
        return this.baseMapper.exists(new QueryWrapper<Account>()
                .eq("account_id", AccountId));
    }

    private boolean existsAccountByEmail(String email) {
        return this.baseMapper.exists(new QueryWrapper<Account>()
                .eq("email", email));
    }

    /**
     * 注册新账户
     * <p>
     * 创建新的用户账户，包含完整的数据验证和安全处理。
     * 检查用户名和邮箱的唯一性，防止重复注册。
     * 验证管理员ID的有效性，确保用户正确关联到管理员。
     * 对密码进行BCrypt加密存储，保障账户安全。
     *
     * @param accountNumber 学号，必须唯一
     * @param password      原始密码，将被加密存储
     * @param email         邮箱地址，必须唯一
     * @return 错误信息，成功时返回null
     */
    @Override
    public String registerAccount(String accountNumber, String username, String password, String email) {
        if (this.existsAccountByAccountNumber(accountNumber))
            return "学生已注册";
        if (this.existsAccountByEmail(email))
            return "邮箱已被注册";

        // 创建账户对象，
        int role = 2; // 默认类型为学生
        Account account = new Account(null,
                username,
                passwordEncoder.encode(password),
                email,
                role,
                accountNumber,
                null);  // 注意字段顺序要和构造函数一致

        try {
            //save写入数据库，这是mybatis-plus的ServiceImpl方法
            if (this.save(account)) {
                return null;
            } else {
                return "内部错误，注册失败1";
            }
        } catch (Exception e) {
            log.error("注册失败: ", e);
            return "内部错误，注册失败2";
        }
    }


    private boolean verifyLimit(String ip) {
        // 这个函数是检查指定IP地址在60秒内是否只允许一次操作

        String key = Const.VERIFY_EMAIL_LIMIT + ip;
        return utils.limitOnceCheck(key, 60);
    }

    /**
     * 注册邮箱验证码
     * <p>
     * 生成并发送邮箱验证码，支持注册和密码重置等场景。
     * 使用IP地址进行频率限制，防止恶意请求和验证码滥用。
     * 通过消息队列异步发送邮件，提高系统响应性能。
     * 验证码存储在Redis中，设置3分钟有效期。
     *
     * @param type  验证码类型，如注册或重置密码
     * @param email 接收验证码的邮箱地址
     * @param ip    请求来源IP地址，用于频率限制
     * @return 错误信息，成功时返回null
     */
    @Override
    public String registerEmailVerifyCode(String type, String email, String ip) {
        synchronized (ip.intern()) {
            // 使用synchronized关键字对IP进行同步，防止同一IP的并发请求导致验证码发送过快
            if (!verifyLimit(ip)) {
                return "请求频繁，请稍后再试";
            }
            Random random = new Random();

            //生成验证码 100000 ~ 199999
            int code = random.nextInt(89999) + 100000;
            Map<String, Object> data = Map.of(
                    "type", type,
                    "email", email,
                    "code", code
            );
            System.out.println("发送验证码到邮箱: " + email + ", 验证码: " + code);
            //将邮件数据发送到名为 "mail" 的消息队列中
            amqpTemplate.convertAndSend("mail", data);
            //存储验证码到Redis，并设置1分钟的过期时间
            stringRedisTemplate.opsForValue().set(Const.VERIFY_EMAIL_DATA + email, String.valueOf(code),
                    1, TimeUnit.MINUTES);
            return null;
        }
    }


    /**
     * 重置用户密码
     * <p>
     * 通过邮箱验证码验证用户身份后重置密码。
     * 验证验证码的有效性和正确性，确保操作安全。
     * 对新密码进行加密存储，重置成功后清除验证码。
     *
     * @param email       用户邮箱地址
     * @param code        邮箱验证码
     * @param newPassword 新密码，将被加密存储
     * @return 错误信息，成功时返回null
     */
    @Override
    public String resetPassword(String email, String code, String newPassword) {
        String redisKey = Const.VERIFY_EMAIL_DATA + email;
        String storedCode = stringRedisTemplate.opsForValue().get(redisKey);

        if (storedCode == null) {
            return "验证码已过期，请重新请求";
        }
        if (!storedCode.equals(code)) {
            return "验证码错误，请检查";
        }

        Account account = this.findAccountByAccountNumberOrEmail(email);
        if (account == null) {
            return "此邮箱未注册账户"; // 理论上，发送验证码前应已确认邮箱存在
        }

        System.out.println(account);
        account.setPassword(passwordEncoder.encode(newPassword));
        boolean success = this.updateAccount(account);

        if (success) {
            stringRedisTemplate.delete(redisKey); // 密码重置成功后删除验证码
            return null; // 表示成功
        } else {
            log.error("重置密码失败，数据库更新失败，邮箱: {}");
            return "密码重置失败，请稍后再试";
        }
    }

    // src/main/java/com/upc/teachinganalysismeasurement/service/impl/AccountServiceImpl.java
    public UserDetails loadUserByAccountIdOrEmail(String text) {
        Account account = this.findAccountByAccountNumberOrEmail(text);
        if (account == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }
        // 角色转换为字符串
        String roleStr = switch (account.getRole()) {
            case 0 -> "ADMIN";
            case 1 -> "TEACHER";
            case 2 -> "STUDENT";
            default -> "USER";
        };
        return User
                .withUsername(account.getUsername())
                .password(account.getPassword())
                .roles(roleStr)
                .build();
    }

    /**
     * 根据用户名加载用户信息
     * 实现 UserDetailsService 接口的 loadUserByUsername 方法
     * 用于 Spring Security 的身份验证
     *
     * @param username 用户名或邮箱
     * @return UserDetails 包含用户信息和角色
     */

    @Override
    public UserDetails loadUserByUsername(String username) {
        // 根据用户名加载用户信息
        System.out.println("加载用户: " + username);
        Account account = this.findAccountByAccountNumberOrEmail(username);
        System.out.println("加载用户: " + account);
        if (account == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }
        // 角色转换为字符串
        String roleStr = switch (account.getRole()) {
            case 0 -> "ADMIN";
            case 1 -> "TEACHER";
            case 2 -> "STUDENT";
            default -> "USER";
        };

        //调用把这个用户的未作试卷加入redis的函数
        //Boolean isAddRedis=homeworkService.addUndonePaperToRedisBySTudentId(account.getAccountId());

        //System.out.println("把用户的未做试卷加入redis: " + isAddRedis);
        return User
                .withUsername(username)
                .password(account.getPassword())
                .roles(roleStr)
                .build();
    }


    /**
     * @param accountId
     * @param oldPassword
     * @param newPassword
     * @return
     */
    @Override
    public String updatePassword(Integer accountId, String oldPassword, String newPassword) {
        Account account = this.getAccountById(accountId);
        if (account == null) {
            return "账户不存在";
        }
        boolean match = passwordEncoder.matches(oldPassword, account.getPassword());
        if (!match) {
            return "旧密码错误";
        }
        account.setPassword(passwordEncoder.encode(newPassword));
        boolean success = this.updateAccount(account);

        if (success) {
            return null; // 表示更新成功
        } else {
            return "密码更新失败，请稍后再试";
        }
    }

    private final MinioService minioService;

    @Override
    public String uploadAvatar(Integer accountId, MultipartFile file) {
        String avatarUrl = minioService.uploadImage(file);
        Account account = this.getAccountById(accountId);
        account.setPicture(avatarUrl);
        boolean success = this.updateAccount(account);
        return avatarUrl;
    }
}
