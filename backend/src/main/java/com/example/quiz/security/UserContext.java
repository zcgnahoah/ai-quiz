package com.example.quiz.security;

import com.example.quiz.common.BizException;
import com.example.quiz.common.ResultCode;

/**
 * 当前登录用户上下文（线程级）
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        return user;
    }

    public static Long requireUserId() {
        return require().getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
