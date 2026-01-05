package com.example.backer.entity.vo.response;

import lombok.Data;

import java.util.Date;
/**
 * 用户授权响应数据传输对象
 *
 * 该VO类用于封装用户登录认证成功后返回给前端的授权信息。
 * 包含用户身份信息、访问令牌和有效期等关键数据，用于客户端的身份验证和权限控制。
 * 通过Lombok注解自动生成getter、setter等基础方法。
 * 主要用于用户登录、注册成功后的响应数据封装和JWT令牌管理。
 * 配合前端token存储机制，实现用户会话管理和API访问授权。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Data
public class AuthorizeVO {
    String username;
    int role;
    String token;
    Date expire;
    Integer accountId;
}
