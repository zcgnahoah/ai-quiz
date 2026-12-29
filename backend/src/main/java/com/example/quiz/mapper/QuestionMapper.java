package com.example.quiz.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.quiz.entity.Question;
import com.example.quiz.vo.QuestionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 随机抽一题，可按分类、难度过滤
     */
    Question selectRandom(@Param("categoryId") Long categoryId,
                          @Param("difficulty") Integer difficulty);

    /**
     * 我的收藏（联查题目与分类，分页）
     */
    IPage<QuestionVO> selectFavoritePage(Page<QuestionVO> page, @Param("userId") Long userId);
}
