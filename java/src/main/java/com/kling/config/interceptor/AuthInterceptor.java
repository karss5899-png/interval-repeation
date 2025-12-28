package com.kling.config.interceptor;

import com.kling.common.context.UserContext;
import com.kling.common.enums.ResultCode;
import com.kling.common.pojo.Result;
import com.kling.common.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 允许 OPTIONS 预检请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        // 获取请求路径
        String requestURI = request.getRequestURI();
        
        // 排除登录和注册接口
        if (requestURI.equals("/api/user/login") || requestURI.equals("/api/user/register")) {
            return true;
        }

        // 获取 token
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            // 尝试从请求参数获取
            token = request.getParameter("token");
        }
        
        // 移除 "Bearer " 前缀（如果有）
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (token == null || token.isEmpty()) {
            return handleUnauthorized(response);
        }

        // 验证 JWT token
        if (!JwtUtil.validateToken(token)) {
            // Token 无效或已过期
            return handleUnauthorized(response);
        }

        // 从 token 中获取用户ID
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            // 无法从 token 中获取用户ID
            return handleUnauthorized(response);
        }

        // 将用户ID存储到线程上下文，方便后续使用
        UserContext.setUserId(userId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求完成后清除线程上下文，避免内存泄漏
        UserContext.clear();
    }

    private boolean handleUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        
        Result<Object> result = Result.error(ResultCode.UNAUTHORIZED);
        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(result));
        return false;
    }
}

