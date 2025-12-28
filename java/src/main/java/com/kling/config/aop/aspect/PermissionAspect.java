package com.kling.config.aop.aspect;

import com.kling.business.service.UserService;
import com.kling.common.BizException;
import com.kling.common.context.UserContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PermissionAspect {
    @Autowired
    private UserService userService;

    @Pointcut("@annotation(com.kling.config.aop.annotation.Permission)")
    public void pointcut() {
    }

    @Around("@annotation(com.kling.config.aop.annotation.Permission)")
    public Object logMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        // 检查是否是管理员
        Long userId = UserContext.getUserId();
        if (userId == null || !userService.isAdmin(userId)) {
            throw new BizException("无权限访问");
        }
        Object result = joinPoint.proceed();

        System.out.println("执行结束");
        return result;
    }
}
