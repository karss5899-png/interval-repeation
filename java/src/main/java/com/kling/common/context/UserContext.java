package com.kling.common.context;

/**
 * 用户上下文，使用ThreadLocal实现线程安全
 * 用于在请求处理过程中存储当前用户信息
 */
public class UserContext {

    private static final ThreadLocal<Long> userIdHolder = new ThreadLocal<>();

    /**
     * 设置当前用户ID
     */
    public static void setUserId(Long userId) {
        userIdHolder.set(userId);
    }

    /**
     * 获取当前用户ID
     */
    public static Long getUserId() {
        return userIdHolder.get();
    }

    /**
     * 清除当前线程的用户信息
     * 必须在请求结束后调用，避免内存泄漏
     */
    public static void clear() {
        userIdHolder.remove();
    }
}

