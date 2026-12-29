package com.example.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "AI 问答请求")
public class ChatDTO {

    @NotBlank(message = "问题不能为空")
    @Size(max = 1000, message = "问题过长，请精简到 1000 字以内")
    private String question;

    @Schema(description = "带上的题目上下文（可选），用于让 AI 围绕这道题讲解")
    private Long questionId;

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
}
