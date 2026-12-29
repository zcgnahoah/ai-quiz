package com.example.quiz.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "AI 问答返回")
public class AiChatVO {

    @Schema(description = "回答内容")
    private String answer;
    @Schema(description = "AI 表示真实大模型返回，FALLBACK 表示本地知识库兜底")
    private String mode;
    @Schema(description = "实际使用的模型名，兜底时为空")
    private String model;
    @Schema(description = "本轮耗时（毫秒）")
    private Long costMs;

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Long getCostMs() { return costMs; }
    public void setCostMs(Long costMs) { this.costMs = costMs; }
}
