package com.example.quiz.mq;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * MQ 实现：app.mq.enabled=true 时生效
 */
@Component
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "true")
public class MqPracticeEventPublisher implements PracticeEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final Queue practiceQueue;

    public MqPracticeEventPublisher(RabbitTemplate rabbitTemplate, Queue practiceQueue) {
        this.rabbitTemplate = rabbitTemplate;
        this.practiceQueue = practiceQueue;
    }

    @Override
    public void publish(PracticeEvent event) {
        rabbitTemplate.convertAndSend(practiceQueue.getName(), event);
    }

    @Override
    public String mode() {
        return "RABBITMQ";
    }
}
