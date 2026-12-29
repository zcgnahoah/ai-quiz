package com.example.quiz.service;

import com.example.quiz.common.PageResult;
import com.example.quiz.vo.QuestionVO;

import java.util.List;
import java.util.Map;

public interface QuestionService {

    /**
     * 随机抽题（不含答案）
     */
    QuestionVO random(Long categoryId, Integer difficulty);

    /**
     * 题目详情（不含答案）
     */
    QuestionVO detail(Long id);

    /**
     * 收藏 / 取消收藏，返回收藏后的状态
     */
    boolean toggleFavorite(Long questionId);

    PageResult<QuestionVO> favoritePage(long pageNum, long pageSize);

    List<Map<String, Object>> categories();
}
