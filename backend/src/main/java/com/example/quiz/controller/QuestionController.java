package com.example.quiz.controller;

import com.example.quiz.common.R;
import com.example.quiz.service.QuestionService;
import com.example.quiz.vo.QuestionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "题目", description = "随机抽题、题目详情（均不返回答案）")
@RestController
@RequestMapping("/api/question")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Operation(summary = "随机抽一题")
    @GetMapping("/random")
    public R<QuestionVO> random(
            @Parameter(description = "分类 ID，不传则全部分类") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "难度 1/2/3") @RequestParam(required = false) Integer difficulty) {
        return R.ok(questionService.random(categoryId, difficulty));
    }

    @Operation(summary = "题目详情（不含答案）")
    @GetMapping("/{id}")
    public R<QuestionVO> detail(@PathVariable Long id) {
        return R.ok(questionService.detail(id));
    }
}
