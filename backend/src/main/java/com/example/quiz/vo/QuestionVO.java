package com.example.quiz.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "题目（答题时不返回答案与解析）")
public class QuestionVO {

    private Long id;
    private Long categoryId;
    private String categoryName;
    private String stem;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    @Schema(description = "1 简单 2 中等 3 困难")
    private Integer difficulty;
    @Schema(description = "当前用户是否已收藏")
    private Boolean favorite;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getStem() { return stem; }
    public void setStem(String stem) { this.stem = stem; }
    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) { this.optionA = optionA; }
    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) { this.optionB = optionB; }
    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) { this.optionC = optionC; }
    public String getOptionD() { return optionD; }
    public void setOptionD(String optionD) { this.optionD = optionD; }
    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }
    public Boolean getFavorite() { return favorite; }
    public void setFavorite(Boolean favorite) { this.favorite = favorite; }
}
