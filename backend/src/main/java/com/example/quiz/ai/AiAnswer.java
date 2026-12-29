package com.example.quiz.ai;

/**
 * 一轮问答的结果
 *
 * @param content 回答正文
 * @param model   实际模型名
 */
public record AiAnswer(String content, String model) {
}
