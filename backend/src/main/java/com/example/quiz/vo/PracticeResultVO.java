package com.example.quiz.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "提交答案后的判题结果")
public class PracticeResultVO {

    private Long questionId;
    @Schema(description = "用户所选 A/B/C/D")
    private String chosen;
    @Schema(description = "正确答案")
    private String answer;
    @Schema(description = "是否答对")
    private Boolean correct;
    @Schema(description = "答案解析")
    private String analysis;

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getChosen() { return chosen; }
    public void setChosen(String chosen) { this.chosen = chosen; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public Boolean getCorrect() { return correct; }
    public void setCorrect(Boolean correct) { this.correct = correct; }
    public String getAnalysis() { return analysis; }
    public void setAnalysis(String analysis) { this.analysis = analysis; }
}
