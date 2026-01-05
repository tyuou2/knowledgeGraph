package com.example.backer.listen;

import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 邮件队列消息监听器
 *
 * 该监听器用于处理RabbitMQ消息队列中的邮件发送任务，实现异步邮件发送功能。
 * 监听名为"mail"的队列，接收邮件发送请求并使用Spring Mail发送邮件。
 * 支持多种邮件类型，包括用户注册验证码和密码重置验证码等场景。
 * 采用异步处理机制，避免邮件发送阻塞主业务流程，提高系统响应性能。
 * 配合Spring Boot Mail和RabbitMQ实现可靠的邮件服务架构。
 * 主要用于用户认证流程中的验证码发送和通知消息推送。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Component
@RabbitListener(queues = "mail")
public class MailQueueListener {
    @Resource
    JavaMailSender sender;

    @Value("${spring.mail.username}")
    String username;

    /**
     * 处理邮件队列消息
     *
     * 接收来自RabbitMQ队列的邮件发送请求，根据邮件类型创建相应的邮件内容。
     * 支持注册验证码和密码重置验证码两种邮件类型。
     * 使用switch表达式根据类型生成不同的邮件模板和内容。
     * 如果邮件类型无效则跳过发送，确保系统稳定性。
     *
     * @param data 邮件数据Map，包含以下字段：
     *             - email: 收件人邮箱地址
     *             - type: 邮件类型（"register"或"reset"）
     *             - code: 验证码数字
     */
    @RabbitHandler
    public void sendMailMessage(Map<String,Object>data){
        String email=(String)data.get("email");
        String type=(String)data.get("type");
        Integer code=(Integer) data.get("code");
        SimpleMailMessage message = switch (type){
            case "register" -> createMessage("欢迎注册", "您的注册验证码为："+code+"有效时间为3分钟，为了保障您的账号安全，请勿向他人泄露验证码。",email);
            case "reset" -> createMessage("重置密码", "您现在正在进行重置密码，验证码为："+code+"有效时间3分钟，如非本人操作，请无视。",email);
            default -> null;
        };

        if (message==null){
            return;
        }
        sender.send(message);
    }
    /**
     * 创建简单邮件消息对象
     *
     * 根据提供的标题、内容和收件人地址创建邮件消息对象。
     * 设置发件人为配置的系统邮箱，确保邮件来源的一致性。
     * 封装邮件创建逻辑，便于维护和复用。
     *
     * @param title 邮件主题标题
     * @param content 邮件正文内容
     * @param email 收件人邮箱地址
     * @return 配置完成的SimpleMailMessage对象，可直接用于发送
     */
    private SimpleMailMessage createMessage(String title,String content,String email){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(username);  // 设置发件人为配置的邮箱账号
        message.setTo(email);
        message.setSubject(title);
        message.setText(content);
        return message;
    }
}