package com.example.quiz.mq;

import com.example.quiz.config.CacheClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 降级实现：本机线程池异步执行。app.mq.enabled=false（默认）时生效
 */
@Component
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "false", matchIfMissing = true)
public class LocalPracticeEventPublisher implements PracticeEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LocalPracticeEventPublisher.class);

    private final CacheClient cacheClient;

    public LocalPracticeEventPublisher(CacheClient cacheClient) {
        this.cacheClient = cacheClient;
    }

    @Override
    @Async("quizExecutor")
    public void publish(PracticeEvent event) {
        // 答题后统计会变化，异步清掉该用户的统计缓存，下次读库重建
        cacheClient.deleteByPrefix("quiz:stats:" + event.userId());
        log.debug("本地异步处理答题事件 userId={}, questionId={}, correct={}",
                event.userId(), event.questionId(), event.correct());
    }

    @Override
    public String mode() {
        return "LOCAL_ASYNC";
    }
}
