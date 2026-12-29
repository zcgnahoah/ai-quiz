package com.example.quiz.security;

/**
 * 登录态：拦截器解析 JWT 后放入 ThreadLocal
 */
public class LoginUser {

    private final Long id;
    private final String username;
    private final String role;

    public LoginUser(Long id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
