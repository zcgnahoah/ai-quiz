package com.example.quiz.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "我的刷题统计")
public class StatsVO {

    @Schema(description = "累计答题数")
    private Long totalCount;
    @Schema(description = "答对数")
    private Long correctCount;
    @Schema(description = "答错数")
    private Long wrongCount;
    @Schema(description = "总正确率（百分比，一位小数）")
    private Double accuracy;
    @Schema(description = "做过的不同题目数")
    private Long questionCount;
    @Schema(description = "今日答题数")
    private Long todayCount;
    @Schema(description = "分类正确率明细")
    private List<CategoryAccuracyVO> categories;

    public Long getTotalCount() { return totalCount; }
    public void setTotalCount(Long totalCount) { this.totalCount = totalCount; }
    public Long getCorrectCount() { return correctCount; }
    public void setCorrectCount(Long correctCount) { this.correctCount = correctCount; }
    public Long getWrongCount() { return wrongCount; }
    public void setWrongCount(Long wrongCount) { this.wrongCount = wrongCount; }
    public Double getAccuracy() { return accuracy; }
    public void setAccuracy(Double accuracy) { this.accuracy = accuracy; }
    public Long getQuestionCount() { return questionCount; }
    public void setQuestionCount(Long questionCount) { this.questionCount = questionCount; }
    public Long getTodayCount() { return todayCount; }
    public void setTodayCount(Long todayCount) { this.todayCount = todayCount; }
    public List<CategoryAccuracyVO> getCategories() { return categories; }
    public void setCategories(List<CategoryAccuracyVO> categories) { this.categories = categories; }
}
