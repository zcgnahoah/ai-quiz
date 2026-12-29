package com.example.quiz.controller;

import com.example.quiz.common.R;
import com.example.quiz.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "分类", description = "题目分类")
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final QuestionService questionService;

    public CategoryController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Operation(summary = "全部分类（免登录，带缓存）")
    @GetMapping("/list")
    public R<List<Map<String, Object>>> list() {
        return R.ok(questionService.categories());
    }
}
