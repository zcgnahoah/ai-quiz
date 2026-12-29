package com.example.quiz.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "登录结果")
public class LoginVO {

    @Schema(description = "JWT，请求头传 Authorization: Bearer <token>")
    private String token;
    private String tokenType = "Bearer";
    @Schema(description = "有效期（秒）")
    private Long expiresIn;
    private UserVO user;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }
    public Long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(Long expiresIn) { this.expiresIn = expiresIn; }
    public UserVO getUser() { return user; }
    public void setUser(UserVO user) { this.user = user; }
}
