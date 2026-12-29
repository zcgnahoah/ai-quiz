package com.example.quiz.mq;

/**
 * 答题事件发布器：有 MQ 走 MQ，没有就本地异步，接口保持一致
 */
public interface PracticeEventPublisher {

    void publish(PracticeEvent event);

    /** 当前使用的实现方式，前端/文档可展示 */
    String mode();
}
