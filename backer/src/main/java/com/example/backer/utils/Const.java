package com.example.backer.utils;
/**
 * 系统常量定义类
 *
 * 该类用于定义系统中使用的各种常量，包括Redis键名、过滤器执行顺序等配置信息。
 * 集中管理系统常量，避免硬编码，提高代码的可维护性和可读性。
 * 包含JWT黑名单管理、邮箱验证限制和过滤器顺序等核心功能的常量定义。
 * 主要用于Redis缓存键名标准化、Spring Security过滤器排序和邮件验证控制。
 * 配合缓存服务、认证过滤器和邮件服务使用，确保系统配置的一致性。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
public class Const {
    public static final String JWT_BLACK_LIST = "jwt:blacklist";

    public static final String VERIFY_EMAIL_LIMIT = "verify:email:limit";
    public static final String VERIFY_EMAIL_DATA = "verify:email:data";

    public static final int ORDER_CORS=-102;

    public static final String VERIFY_PAPER_UNDO="verify:paper:undo";

    public static final int Paper_REDIS_EXPIRE=180;//6个月
}
