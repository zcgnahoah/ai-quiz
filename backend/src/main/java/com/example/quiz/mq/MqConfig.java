package com.example.quiz.mq;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 只有显式把 app.mq.enabled 设为 true 时才会创建 MQ 相关 Bean，
 * 本地没装 RabbitMQ 时完全不受影响。
 */
@Configuration
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "true")
public class MqConfig {

    @Bean
    public Queue practiceQueue(@Value("${app.mq.practice-queue:quiz.practice.queue}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
