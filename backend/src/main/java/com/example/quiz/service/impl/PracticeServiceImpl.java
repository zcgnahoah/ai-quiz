package com.example.quiz.service.impl;

import com.example.quiz.common.BizException;
import com.example.quiz.common.ResultCode;
import com.example.quiz.config.CacheClient;
import com.example.quiz.dto.AnswerSubmitDTO;
import com.example.quiz.entity.PracticeRecord;
import com.example.quiz.entity.Question;
import com.example.quiz.mapper.PracticeRecordMapper;
import com.example.quiz.mapper.QuestionMapper;
import com.example.quiz.mq.PracticeEvent;
import com.example.quiz.mq.PracticeEventPublisher;
import com.example.quiz.security.UserContext;
import com.example.quiz.service.PracticeService;
import com.example.quiz.vo.CategoryAccuracyVO;
import com.example.quiz.vo.PracticeResultVO;
import com.example.quiz.vo.StatsVO;
import com.example.quiz.vo.WrongQuestionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;

@Service
public class PracticeServiceImpl implements PracticeService {

    private static final Logger log = LoggerFactory.getLogger(PracticeServiceImpl.class);

    private final QuestionMapper questionMapper;
    private final PracticeRecordMapper practiceRecordMapper;
    private final PracticeEventPublisher eventPublisher;
    private final CacheClient cacheClient;

    public PracticeServiceImpl(QuestionMapper questionMapper,
                               PracticeRecordMapper practiceRecordMapper,
                               PracticeEventPublisher eventPublisher,
                               CacheClient cacheClient) {
        this.questionMapper = questionMapper;
        this.practiceRecordMapper = practiceRecordMapper;
        this.eventPublisher = eventPublisher;
        this.cacheClient = cacheClient;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PracticeResultVO submit(AnswerSubmitDTO dto) {
        Long userId = UserContext.requireUserId();
        Question question = questionMapper.selectById(dto.getQuestionId());
        if (question == null) {
            throw new BizException(ResultCode.NOT_FOUND, "题目不存在");
        }

        boolean correct = question.getAnswer().equalsIgnoreCase(dto.getChosen());

        PracticeRecord record = new PracticeRecord();
        record.setUserId(userId);
        record.setQuestionId(question.getId());
        record.setChosen(dto.getChosen());
        record.setIsCorrect(correct ? 1 : 0);
        record.setCostSeconds(dto.getCostSeconds() == null ? 0 : dto.getCostSeconds());
        practiceRecordMapper.insert(record);

        // 统计已变化：异步失效缓存（有 MQ 走 MQ，没有走本地线程池）
        eventPublisher.publish(new PracticeEvent(userId, question.getId(), correct));

        log.info("用户 {} 答{}题目 {}", userId, correct ? "对" : "错", question.getId());

        PracticeResultVO vo = new PracticeResultVO();
        vo.setQuestionId(question.getId());
        vo.setChosen(dto.getChosen());
        vo.setAnswer(question.getAnswer());
        vo.setCorrect(correct);
        vo.setAnalysis(question.getAnalysis());
        return vo;
    }

    @Override
    public StatsVO stats() {
        Long userId = UserContext.requireUserId();
        String key = "quiz:stats:" + userId;

        StatsVO cached = cacheClient.get(key, StatsVO.class);
        if (cached != null) {
            return cached;
        }

        StatsVO stats = practiceRecordMapper.selectOverview(userId);
        if (stats == null) {
            stats = new StatsVO();
            stats.setTotalCount(0L);
            stats.setCorrectCount(0L);
            stats.setQuestionCount(0L);
            stats.setTodayCount(0L);
        }
        long total = stats.getTotalCount() == null ? 0 : stats.getTotalCount();
        long correct = stats.getCorrectCount() == null ? 0 : stats.getCorrectCount();
        stats.setTotalCount(total);
        stats.setCorrectCount(correct);
        stats.setWrongCount(total - correct);
        stats.setAccuracy(percent(correct, total));

        List<CategoryAccuracyVO> categories = practiceRecordMapper.selectCategoryAccuracy(userId);
        for (CategoryAccuracyVO item : categories) {
            if (item.getAccuracy() == null) {
                item.setAccuracy(percent(
                        item.getCorrectCount() == null ? 0 : item.getCorrectCount(),
                        item.getTotalCount() == null ? 0 : item.getTotalCount()));
            }
        }
        stats.setCategories(categories);

        // 统计读多写少，缓存 60 秒；答题事件会主动清掉
        cacheClient.set(key, stats, Duration.ofSeconds(60));
        return stats;
    }

    @Override
    public List<WrongQuestionVO> wrongList(int limit) {
        Long userId = UserContext.requireUserId();
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        return practiceRecordMapper.selectWrongList(userId, safeLimit);
    }

    private Double percent(long part, long total) {
        if (total <= 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(part * 100.0 / total)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
