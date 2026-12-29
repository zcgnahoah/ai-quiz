package com.example.quiz.mq;

import com.example.quiz.config.CacheClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * MQ 消费者：答题后清理统计缓存
 */
@Component
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "true")
public class PracticeEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PracticeEventConsumer.class);

    private final CacheClient cacheClient;

    public PracticeEventConsumer(CacheClient cacheClient) {
        this.cacheClient = cacheClient;
    }

    @RabbitListener(queues = "${app.mq.practice-queue:quiz.practice.queue}")
    public void onPractice(PracticeEvent event) {
        cacheClient.deleteByPrefix("quiz:stats:" + event.userId());
        log.info("MQ 消费答题事件 userId={}, questionId={}, correct={}",
                event.userId(), event.questionId(), event.correct());
    }
}
