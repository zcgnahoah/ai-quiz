package com.example.quiz.service;

import com.example.quiz.dto.ChatDTO;
import com.example.quiz.vo.AiChatVO;
import com.example.quiz.vo.ChatMessageVO;

import java.util.List;

public interface AiChatService {

    AiChatVO chat(ChatDTO dto);

    List<ChatMessageVO> history(int limit);

    /**
     * 当前 AI 状态，前端用来提示用户「当前是真实大模型还是本地兜底」
     */
    String status();
}
