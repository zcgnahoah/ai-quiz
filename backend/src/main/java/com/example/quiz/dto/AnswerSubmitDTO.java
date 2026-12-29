package com.example.quiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "提交答案")
public class AnswerSubmitDTO {

    @NotNull(message = "题目 ID 不能为空")
    private Long questionId;

    @NotBlank(message = "请选择答案")
    @Pattern(regexp = "^[ABCD]$", message = "答案只能是 A/B/C/D")
    private String chosen;

    @Min(value = 0, message = "耗时不能为负")
    @Max(value = 3600, message = "单题耗时超过上限")
    @Schema(description = "本题耗时（秒），不传按 0 处理")
    private Integer costSeconds;

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getChosen() { return chosen; }
    public void setChosen(String chosen) { this.chosen = chosen; }
    public Integer getCostSeconds() { return costSeconds; }
    public void setCostSeconds(Integer costSeconds) { this.costSeconds = costSeconds; }
}
