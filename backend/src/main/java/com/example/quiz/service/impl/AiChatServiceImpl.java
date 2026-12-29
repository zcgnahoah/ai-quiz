package com.example.quiz.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.quiz.ai.AiAnswer;
import com.example.quiz.ai.AiClient;
import com.example.quiz.dto.ChatDTO;
import com.example.quiz.entity.ChatMessage;
import com.example.quiz.entity.Question;
import com.example.quiz.mapper.ChatMessageMapper;
import com.example.quiz.mapper.QuestionMapper;
import com.example.quiz.security.UserContext;
import com.example.quiz.service.AiChatService;
import com.example.quiz.vo.AiChatVO;
import com.example.quiz.vo.ChatMessageVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AiChatServiceImpl implements AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatServiceImpl.class);

    private static final String SYSTEM_PROMPT = """
            你是一位耐心、专业的 Java 后端面试辅导老师，面向准备校招的本科生。
            要求：
            1. 用中文回答，先给结论，再解释原因，必要时给一小段代码示例；
            2. 回答控制在 400 字以内，避免大段罗列；
            3. 如果用户问的是八股题，按「结论 + 原理 + 面试怎么说」的结构组织；
            4. 不确定的内容直接说不确定，不要编造。
            """;

    private static final Pattern CHINESE = Pattern.compile("[\\u4e00-\\u9fa5]+");
    private static final Pattern ENGLISH = Pattern.compile("[A-Za-z]{2,}");

    private final AiClient aiClient;
    private final ChatMessageMapper chatMessageMapper;
    private final QuestionMapper questionMapper;

    public AiChatServiceImpl(AiClient aiClient,
                             ChatMessageMapper chatMessageMapper,
                             QuestionMapper questionMapper) {
        this.aiClient = aiClient;
        this.chatMessageMapper = chatMessageMapper;
        this.questionMapper = questionMapper;
    }

    @Override
    public AiChatVO chat(ChatDTO dto) {
        Long userId = UserContext.requireUserId();
        long start = System.currentTimeMillis();

        // 1. 先落用户提问，保证历史完整
        saveMessage(userId, "USER", dto.getQuestion());

        // 2. 组装上下文：如果带着题目来，把题干、选项、答案、解析一起给模型
        Question question = dto.getQuestionId() == null ? null
                : questionMapper.selectById(dto.getQuestionId());
        String userPrompt = buildPrompt(dto.getQuestion(), question);

        // 3. 真实大模型
        AiAnswer answer = aiClient.ask(SYSTEM_PROMPT, userPrompt);
        String mode = "AI";
        String content;
        String model = null;

        if (answer == null) {
            // 4. 兜底：没密钥 / 超时 / 报错，都不让用户看到错误页
            mode = "FALLBACK";
            content = fallback(dto.getQuestion(), question);
        } else {
            content = answer.content();
            model = answer.model();
        }

        saveMessage(userId, "ASSISTANT", content);

        AiChatVO vo = new AiChatVO();
        vo.setAnswer(content);
        vo.setMode(mode);
        vo.setModel(model);
        vo.setCostMs(System.currentTimeMillis() - start);
        return vo;
    }

    @Override
    public List<ChatMessageVO> history(int limit) {
        Long userId = UserContext.requireUserId();
        int size = Math.min(Math.max(limit, 1), 100);
        Page<ChatMessage> page = new Page<>(1, size);
        List<ChatMessage> records = chatMessageMapper.selectPage(page,
                Wrappers.<ChatMessage>lambdaQuery()
                        .eq(ChatMessage::getUserId, userId)
                        .orderByDesc(ChatMessage::getCreateTime)
                        .orderByDesc(ChatMessage::getId)).getRecords();

        List<ChatMessage> ordered = new ArrayList<>(records);
        Collections.reverse(ordered);

        List<ChatMessageVO> result = new ArrayList<>();
        for (ChatMessage message : ordered) {
            ChatMessageVO vo = new ChatMessageVO();
            vo.setId(message.getId());
            vo.setRole(message.getRole());
            vo.setContent(message.getContent());
            vo.setCreateTime(message.getCreateTime());
            result.add(vo);
        }
        return result;
    }

    @Override
    public String status() {
        return aiClient.available() ? "AI" : "FALLBACK";
    }

    private void saveMessage(Long userId, String role, String content) {
        ChatMessage message = new ChatMessage();
        message.setUserId(userId);
        message.setRole(role);
        message.setContent(content);
        chatMessageMapper.insert(message);
    }

    private String buildPrompt(String question, Question ref) {
        if (ref == null) {
            return question;
        }
        return """
                我正在练这道面试题，请围绕它讲解，并告诉我面试时该怎么回答。

                【题干】%s
                A. %s
                B. %s
                C. %s
                D. %s
                【正确答案】%s
                【标准解析】%s

                我的问题：%s
                """.formatted(ref.getStem(), ref.getOptionA(), ref.getOptionB(),
                ref.getOptionC(), ref.getOptionD(), ref.getAnswer(),
                ref.getAnalysis(), question);
    }

    /**
     * 本地兜底：从题库里按关键词相似度找最相关的一题，返回整理过的解析。
     * 没有命中就给出通用引导，保证任何输入都有可读输出。
     */
    private String fallback(String question, Question ref) {
        StringBuilder sb = new StringBuilder();
        sb.append("（当前未配置大模型密钥，以下内容由本地题库知识库生成）\n\n");

        Question target = ref != null ? ref : matchQuestion(question);
        if (target != null) {
            sb.append("【相关题目】").append(target.getStem()).append('\n');
            sb.append("【正确答案】").append(target.getAnswer()).append('\n');
            sb.append("【解析】").append(target.getAnalysis()).append('\n');
            sb.append("\n面试时建议这样回答：先给结论（").append(target.getAnswer())
                    .append("），再讲原理，最后补一句你踩过的坑或项目里的实际用法。");
        } else {
            sb.append("题库里暂时没有和这个问题高度相关的题目。你可以：\n");
            sb.append("1. 换个更具体的问法，比如「HashMap 为什么线程不安全」「MySQL 索引失效的场景」；\n");
            sb.append("2. 或者先在刷题页练习相关分类，再回来让我围绕那道题讲解。\n\n");
            sb.append("提示：在 application.yml 里配置 app.ai.api-key（或环境变量 AI_API_KEY）后，"
                    + "这里会直接切换到真实大模型回答。");
        }
        return sb.toString();
    }

    /**
     * 用中文 2-gram + 英文单词做相似度打分，从题库里挑最相关的一题
     */
    private Question matchQuestion(String question) {
        List<String> grams = buildGrams(question);
        if (grams.isEmpty()) {
            return null;
        }
        List<Question> all = questionMapper.selectList(null);
        Question best = null;
        int bestScore = 0;
        for (Question candidate : all) {
            String text = (candidate.getStem() + " " + candidate.getAnalysis()
                    + " " + candidate.getOptionA() + " " + candidate.getOptionB()
                    + " " + candidate.getOptionC() + " " + candidate.getOptionD()).toLowerCase();
            int score = 0;
            for (String gram : grams) {
                if (text.contains(gram)) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        log.debug("本地兜底匹配, 命中分={}, 题目={}", bestScore, best == null ? "无" : best.getId());
        // 至少命中 2 个片段才算相关，避免乱答
        return bestScore >= 2 ? best : null;
    }

    private List<String> buildGrams(String text) {
        List<String> grams = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return grams;
        }
        Matcher chinese = CHINESE.matcher(text);
        while (chinese.find()) {
            String segment = chinese.group();
            for (int i = 0; i + 2 <= segment.length(); i++) {
                grams.add(segment.substring(i, i + 2));
            }
        }
        Matcher english = ENGLISH.matcher(text);
        while (english.find()) {
            grams.add(english.group().toLowerCase());
        }
        return grams;
    }
}
