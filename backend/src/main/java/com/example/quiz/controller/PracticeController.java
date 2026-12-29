package com.example.quiz.controller;

import com.example.quiz.common.R;
import com.example.quiz.dto.AnswerSubmitDTO;
import com.example.quiz.service.PracticeService;
import com.example.quiz.vo.PracticeResultVO;
import com.example.quiz.vo.StatsVO;
import com.example.quiz.vo.WrongQuestionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "练习", description = "提交答案、统计、错题本")
@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    private final PracticeService practiceService;

    public PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    @Operation(summary = "提交答案并判题")
    @PostMapping("/submit")
    public R<PracticeResultVO> submit(@Valid @RequestBody AnswerSubmitDTO dto) {
        return R.ok(practiceService.submit(dto));
    }

    @Operation(summary = "我的刷题统计")
    @GetMapping("/stats")
    public R<StatsVO> stats() {
        return R.ok(practiceService.stats());
    }

    @Operation(summary = "错题本")
    @GetMapping("/wrong")
    public R<List<WrongQuestionVO>> wrong(@RequestParam(defaultValue = "20") int limit) {
        return R.ok(practiceService.wrongList(limit));
    }
}
