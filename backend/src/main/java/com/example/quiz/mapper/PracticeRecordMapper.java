package com.example.quiz.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.quiz.entity.PracticeRecord;
import com.example.quiz.vo.CategoryAccuracyVO;
import com.example.quiz.vo.StatsVO;
import com.example.quiz.vo.WrongQuestionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PracticeRecordMapper extends BaseMapper<PracticeRecord> {

    /**
     * 总览：总答题数、正确数、覆盖题目数、今日答题数（聚合查询）
     */
    StatsVO selectOverview(@Param("userId") Long userId);

    /**
     * 各分类正确率（三表联查 + 分组 + 百分比计算）
     */
    List<CategoryAccuracyVO> selectCategoryAccuracy(@Param("userId") Long userId);

    /**
     * 错题本：每道题取最近一次作答，筛出结果为错的（子查询 + 联查）
     */
    List<WrongQuestionVO> selectWrongList(@Param("userId") Long userId, @Param("limit") Integer limit);
}
