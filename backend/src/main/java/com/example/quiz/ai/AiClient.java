package com.example.quiz.ai;

import com.example.quiz.config.AiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 大模型客户端：面向任意 OpenAI 兼容的 /v1/chat/completions 接口。
 * 没配置 api-key、超时、返回异常时统一返回 null，由上层走本地兜底，保证演示不崩。
 */
@Component
public class AiClient {

    private static final Logger log = LoggerFactory.getLogger(AiClient.class);

    private final AiProperties properties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public AiClient(AiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(Math.max(5, properties.getTimeoutSeconds())));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public boolean available() {
        return properties.available();
    }

    /**
     * @return null 表示本次调用失败（未配置 / 超时 / 非 2xx），调用方应兜底
     */
    public AiAnswer ask(String systemPrompt, String userPrompt) {
        if (!available()) {
            return null;
        }

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", properties.getModel());
        body.put("messages", messages);
        body.put("temperature", 0.7);
        body.put("max_tokens", 800);

        long start = System.currentTimeMillis();
        try {
            String raw = restClient.post()
                    .uri(properties.getApiUrl())
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(raw);
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            if (contentNode.isMissingNode() || contentNode.asText().isBlank()) {
                log.warn("大模型返回内容为空, 原始响应={}", raw);
                return null;
            }
            log.info("大模型调用成功, 耗时 {}ms, model={}", System.currentTimeMillis() - start, properties.getModel());
            return new AiAnswer(contentNode.asText().trim(), properties.getModel());
        } catch (Exception e) {
            // 超时、限流、密钥错误等都在这里兜住
            log.warn("大模型调用失败，将走本地兜底: {}", e.getMessage());
            return null;
        }
    }
}
