package com.example.quiz.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 大模型配置，对应 application.yml 的 app.ai.*
 */
@Component
@ConfigurationProperties(prefix = "app.ai")
public class AiProperties {

    /** OpenAI 兼容的 chat/completions 地址 */
    private String apiUrl = "https://api.deepseek.com/v1/chat/completions";

    /** 密钥，走环境变量 AI_API_KEY，不写死在代码里 */
    private String apiKey = "";

    private String model = "deepseek-chat";

    private int timeoutSeconds = 30;

    /** 没配密钥时是否走本地知识库兜底回答 */
    private boolean fallbackEnabled = true;

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public boolean isFallbackEnabled() {
        return fallbackEnabled;
    }

    public void setFallbackEnabled(boolean fallbackEnabled) {
        this.fallbackEnabled = fallbackEnabled;
    }

    public boolean available() {
        return apiKey != null && !apiKey.isBlank();
    }
}
