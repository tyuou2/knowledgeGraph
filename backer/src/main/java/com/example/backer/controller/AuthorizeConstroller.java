package com.example.backer.controller;


import com.example.backer.commom.Result;
import com.example.backer.service.AccountService;
import com.example.backer.utils.Const;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * 用户认证授权控制器
 *
 * 该控制器类负责处理用户认证相关的HTTP请求，包括邮箱验证码发送、用户注册、密码重置等功能。
 * 通过@RestController注解标识为REST控制器，提供RESTful API接口。
 * 所有接口都无需认证，主要服务于用户登录前的账户管理操作。
 * 主要功能包括邮箱验证码管理、新用户注册、密码重置等认证相关业务。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@RestController
@RequestMapping("/auth")
public class AuthorizeConstroller {
    @Resource
    AccountService service;

    @Resource
    StringRedisTemplate stringRedisTemplate;
    /**
     * 请求邮箱验证码
     *
     * 向指定邮箱发送验证码，用于用户注册或密码重置等操作。
     * 验证码会存储在Redis中，设置过期时间，支持防重复发送机制。
     * 会记录请求来源IP地址，用于安全防护和频率限制。
     *
     * @param email 目标邮箱地址
     * @param type 验证码类型，如"register"（注册）或"reset"（重置密码）
     * @param request HTTP请求对象，用于获取客户端IP地址
     * @return RestBean<Void> 发送结果的响应对象
     */
    @GetMapping("/askcode")
    public Result<Void> askVerifyCode(@RequestParam String email,
                                        @RequestParam String type,
                                        HttpServletRequest request) {
        //使用@RequestParam接受来自前端的参数，HttpServletRequest request 参数是 Spring 框架自动注入的
        //当你在控制器方法中声明 HttpServletRequest 参数时，Spring 会自动将当前的 HTTP 请求对象注入进来

        //获取信息，成功就返回null，失败返回错误信息
        String message = service.registerEmailVerifyCode(type, email, request.getRemoteAddr());

        System.out.println("控制类"+message);
        //判断是否成功，成功返回RestBean.success()，失败返回RestBean.failure(400, message)，就是把错误信息返回给前端
        return message == null ? Result.success() : Result.fail(400, message);
    }
    /**
     * 用户注册接口
     *
     * 处理新用户的注册请求，包括验证码校验、管理员ID验证、账户创建等步骤。
     * 验证流程包括：邮箱验证码校验、管理员身份验证、用户名邮箱唯一性检查。
     * 注册成功后会删除Redis中的验证码，防止重复使用。
     * 新注册用户会被分配给指定的管理员进行管理。
     *
     * @param username 用户名，必须唯一
     * @param password 用户密码，会进行加密存储
     * @param email 用户邮箱，必须唯一且已验证
     * @param code 邮箱验证码，用于验证邮箱所有权
     * @return RestBean<Void> 注册结果的响应对象
     */
    @PostMapping("/register")
    public Result<Void> registerAccount(@RequestParam String accountNumber,
                                        @RequestParam String username,
                                          @RequestParam String password,
                                          @RequestParam String email,
                                          @RequestParam String code) {
        // 根据key从Redis中获取验证码
        String redisCode = stringRedisTemplate.opsForValue().get(Const.VERIFY_EMAIL_DATA + email);

        //不存在或者不相等，说明验证码不正确或已过期
        if (redisCode == null || !redisCode.equals(code)) {
            return Result.fail(400, "验证码不正确或已过期");
        }



        // 调用服务层注册账户方法
        String message = service.registerAccount(accountNumber,username, password, email);

        if(message == null) {
            stringRedisTemplate.delete(Const.VERIFY_EMAIL_DATA + email);
        }

        return message == null ? Result.success() : Result.fail(400, message);
    }
    /**
     *忘记密码接口
     *
     * 处理用户忘记密码后的修改请求，通过邮箱验证码验证用户身份。
     * 验证通过后更新用户密码，新密码会进行加密存储。
     * 重置成功后会删除Redis中的验证码，防止重复使用。
     * 该接口无需用户登录，仅通过邮箱验证码确认身份。
     *
     * @param email 用户邮箱地址，用于确定要重置密码的账户
     * @param code 邮箱验证码，用于验证用户身份
     * @param password 新密码，会进行加密存储
     * @return Result<Void> 重置结果的响应对象
     */
    // 新增：处理重置密码请求的端点
    @PostMapping("/reset_password")
    public Result<Void> resetPassword(@RequestParam String email,
                                        @RequestParam String code,
                                        @RequestParam String password) {
        String message = service.resetPassword(email, code, password);
        if (message == null) {
            return Result.success();
        } else {
            return Result.fail(400, message);
        }
    }
}
