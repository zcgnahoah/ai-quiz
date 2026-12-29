package com.example.quiz.mq;

/**
 * 答题事件：用于异步失效「我的统计」缓存
 */
public record PracticeEvent(Long userId, Long questionId, boolean correct) {
}
