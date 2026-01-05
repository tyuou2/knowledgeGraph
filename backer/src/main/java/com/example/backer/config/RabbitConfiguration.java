package com.example.backer.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * RabbitMQ消息队列配置类
 *
 * 该配置类负责配置RabbitMQ消息队列相关组件，包括消息转换器和队列定义。
 * 通过@Configuration注解标识为Spring配置类，提供RabbitMQ运行时所需的Bean定义。
 * 主要配置邮件发送队列和消息序列化转换功能。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Configuration
public class RabbitConfiguration {
    /**
     * 配置消息转换器
     *
     * 创建并配置RabbitMQ消息转换器，用于处理消息的序列化和反序列化。
     * 使用SimpleMessageConverter进行消息转换，并添加安全的反序列化白名单，
     * 允许反序列化java.util.*和java.lang.*包下的基础类型，确保消息传输的安全性。
     *
     * @return MessageConverter 配置好的消息转换器实例
     */
    @Bean
    public MessageConverter messageConverter() {
        //基础的消息转换器
        SimpleMessageConverter converter = new SimpleMessageConverter();
        // 允许反序列化 java.util.CollSer 类，添加安全白名单，只允许反序列化 java.util.* 和 java.lang.* 包下的类，防止不安全的反序列化攻击
        converter.addAllowedListPatterns("java.util.*", "java.lang.*");
        return converter;
    }
    /**
     * 配置邮件发送队列
     *
     * 创建一个名为"mail"的持久化消息队列，用于处理邮件发送任务。
     * 队列配置为持久化存储，确保消息在服务重启后不会丢失，
     * 非排他性和非自动删除，保证队列的稳定性和可靠性。
     *
     * @return Queue 邮件发送队列实例
     */
    @Bean
    public Queue mailQueue() {
        // 创建一个名为"mail"的持久化队列
        return new Queue("mail", true, false, false, null);
    }


    @Bean
    public Queue paperCacheQueue() {
        // 创建一个名为"paper-cache"的持久化队列
        return new Queue("paper_cache", true, false, false, null);
    }



    // 普通交换机
    @Bean
    public DirectExchange normalExchange() {
        return new DirectExchange("normal_exchange");
    }

    // 死信交换机
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange("dead_letter_exchange");
    }

    // 普通队列（绑定死信交换机）
    @Bean
    public Queue normalQueue() {
        return QueueBuilder.durable("normal_queue")
                .withArgument("x-dead-letter-exchange", "dead_letter_exchange") // 指定死信交换机
                .withArgument("x-dead-letter-routing-key", "dead") // 指定死信路由键
                .build();
    }

    // 死信队列
    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable("dead_letter_queue").build();
    }

    // 绑定普通队列到普通交换机
    @Bean
    public Binding normalBinding(Queue normalQueue, DirectExchange normalExchange) {
        return BindingBuilder.bind(normalQueue).to(normalExchange).with("normal");
    }

    // 绑定死信队列到死信交换机
    @Bean
    public Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with("dead");
    }
}