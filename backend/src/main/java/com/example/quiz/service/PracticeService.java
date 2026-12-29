package com.example.quiz.service;

import com.example.quiz.dto.AnswerSubmitDTO;
import com.example.quiz.vo.PracticeResultVO;
import com.example.quiz.vo.StatsVO;
import com.example.quiz.vo.WrongQuestionVO;

import java.util.List;

public interface PracticeService {

    /**
     * 提交答案并判题，返回正确答案与解析
     */
    PracticeResultVO submit(AnswerSubmitDTO dto);

    /**
     * 我的刷题统计（带缓存）
     */
    StatsVO stats();

    /**
     * 错题本
     */
    List<WrongQuestionVO> wrongList(int limit);
}
