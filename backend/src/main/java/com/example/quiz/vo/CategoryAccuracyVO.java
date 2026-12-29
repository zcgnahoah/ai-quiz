package com.example.quiz.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "单个分类的答题正确率")
public class CategoryAccuracyVO {

    private Long categoryId;
    private String categoryName;
    private Long totalCount;
    private Long correctCount;
    @Schema(description = "正确率，百分比保留一位小数")
    private Double accuracy;

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Long getTotalCount() { return totalCount; }
    public void setTotalCount(Long totalCount) { this.totalCount = totalCount; }
    public Long getCorrectCount() { return correctCount; }
    public void setCorrectCount(Long correctCount) { this.correctCount = correctCount; }
    public Double getAccuracy() { return accuracy; }
    public void setAccuracy(Double accuracy) { this.accuracy = accuracy; }
}
