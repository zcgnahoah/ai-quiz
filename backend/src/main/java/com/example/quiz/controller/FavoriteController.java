package com.example.quiz.controller;

import com.example.quiz.common.PageResult;
import com.example.quiz.common.R;
import com.example.quiz.service.QuestionService;
import com.example.quiz.vo.QuestionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "收藏", description = "题目收藏与列表")
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    private final QuestionService questionService;

    public FavoriteController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Operation(summary = "收藏题目", description = "返回 true 表示已收藏")
    @PostMapping("/{questionId}")
    public R<Boolean> add(@PathVariable Long questionId) {
        return R.ok(questionService.toggleFavorite(questionId));
    }

    @Operation(summary = "取消收藏", description = "返回 false 表示已取消")
    @DeleteMapping("/{questionId}")
    public R<Boolean> remove(@PathVariable Long questionId) {
        return R.ok(questionService.toggleFavorite(questionId));
    }

    @Operation(summary = "我的收藏列表（分页）")
    @GetMapping("/list")
    public R<PageResult<QuestionVO>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize) {
        return R.ok(questionService.favoritePage(pageNum, pageSize));
    }
}
