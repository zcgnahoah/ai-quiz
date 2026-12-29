package com.example.quiz.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.quiz.common.BizException;
import com.example.quiz.common.PageResult;
import com.example.quiz.common.ResultCode;
import com.example.quiz.config.CacheClient;
import com.example.quiz.entity.Category;
import com.example.quiz.entity.Favorite;
import com.example.quiz.entity.Question;
import com.example.quiz.mapper.CategoryMapper;
import com.example.quiz.mapper.FavoriteMapper;
import com.example.quiz.mapper.QuestionMapper;
import com.example.quiz.security.UserContext;
import com.example.quiz.service.QuestionService;
import com.example.quiz.vo.QuestionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuestionServiceImpl implements QuestionService {

    private static final Logger log = LoggerFactory.getLogger(QuestionServiceImpl.class);

    private final QuestionMapper questionMapper;
    private final CategoryMapper categoryMapper;
    private final FavoriteMapper favoriteMapper;
    private final CacheClient cacheClient;

    public QuestionServiceImpl(QuestionMapper questionMapper,
                               CategoryMapper categoryMapper,
                               FavoriteMapper favoriteMapper,
                               CacheClient cacheClient) {
        this.questionMapper = questionMapper;
        this.categoryMapper = categoryMapper;
        this.favoriteMapper = favoriteMapper;
        this.cacheClient = cacheClient;
    }

    @Override
    public QuestionVO random(Long categoryId, Integer difficulty) {
        Question question = questionMapper.selectRandom(categoryId, difficulty);
        if (question == null) {
            throw new BizException(ResultCode.NOT_FOUND, "该条件下暂时没有题目");
        }
        QuestionVO vo = toVO(question);
        vo.setFavorite(isFavorite(UserContext.requireUserId(), question.getId()));
        return vo;
    }

    @Override
    public QuestionVO detail(Long id) {
        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new BizException(ResultCode.NOT_FOUND, "题目不存在");
        }
        QuestionVO vo = toVO(question);
        vo.setFavorite(isFavorite(UserContext.requireUserId(), id));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleFavorite(Long questionId) {
        Long userId = UserContext.requireUserId();
        if (questionMapper.selectById(questionId) == null) {
            throw new BizException(ResultCode.NOT_FOUND, "题目不存在");
        }
        Favorite exists = favoriteMapper.selectOne(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getQuestionId, questionId));
        boolean result;
        if (exists == null) {
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setQuestionId(questionId);
            favoriteMapper.insert(favorite);
            result = true;
        } else {
            favoriteMapper.deleteById(exists.getId());
            result = false;
        }
        cacheClient.deleteByPrefix("quiz:fav:" + userId);
        log.info("用户 {} {} 收藏题目 {}", userId, result ? "添加" : "取消", questionId);
        return result;
    }

    @Override
    public PageResult<QuestionVO> favoritePage(long pageNum, long pageSize) {
        Long userId = UserContext.requireUserId();
        Page<QuestionVO> page = new Page<>(pageNum, pageSize);
        IPage<QuestionVO> result = questionMapper.selectFavoritePage(page, userId);
        List<QuestionVO> records = result.getRecords();
        for (QuestionVO vo : records) {
            vo.setFavorite(true);
        }
        return PageResult.of(result.getTotal(), records);
    }

    @Override
    public List<Map<String, Object>> categories() {
        String key = "quiz:category:list";
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cached = cacheClient.get(key, List.class);
        if (cached != null) {
            return cached;
        }
        List<Category> list = categoryMapper.selectList(
                Wrappers.<Category>lambdaQuery().orderByAsc(Category::getSortOrder));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Category category : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", category.getId());
            item.put("name", category.getName());
            item.put("description", category.getDescription());
            result.add(item);
        }
        // 分类基本不变，缓存 10 分钟
        cacheClient.set(key, result, Duration.ofMinutes(10));
        return result;
    }

    private boolean isFavorite(Long userId, Long questionId) {
        Long count = favoriteMapper.selectCount(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getQuestionId, questionId));
        return count != null && count > 0;
    }

    private QuestionVO toVO(Question question) {
        QuestionVO vo = new QuestionVO();
        vo.setId(question.getId());
        vo.setCategoryId(question.getCategoryId());
        vo.setStem(question.getStem());
        vo.setOptionA(question.getOptionA());
        vo.setOptionB(question.getOptionB());
        vo.setOptionC(question.getOptionC());
        vo.setOptionD(question.getOptionD());
        vo.setDifficulty(question.getDifficulty());
        Category category = categoryMapper.selectById(question.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        return vo;
    }
}
