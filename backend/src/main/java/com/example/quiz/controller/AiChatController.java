package com.example.quiz.controller;

import com.example.quiz.common.R;
import com.example.quiz.dto.ChatDTO;
import com.example.quiz.service.AiChatService;
import com.example.quiz.vo.AiChatVO;
import com.example.quiz.vo.ChatMessageVO;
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

@Tag(name = "AI 问答", description = "大模型问答与历史记录")
@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @Operation(summary = "向 AI 提问", description = "mode=AI 表示真实大模型，FALLBACK 表示本地题库兜底")
    @PostMapping("/chat")
    public R<AiChatVO> chat(@Valid @RequestBody ChatDTO dto) {
        return R.ok(aiChatService.chat(dto));
    }

    @Operation(summary = "对话历史")
    @GetMapping("/history")
    public R<List<ChatMessageVO>> history(@RequestParam(defaultValue = "20") int limit) {
        return R.ok(aiChatService.history(limit));
    }

    @Operation(summary = "AI 状态")
    @GetMapping("/status")
    public R<String> status() {
        return R.ok(aiChatService.status());
    }
}
