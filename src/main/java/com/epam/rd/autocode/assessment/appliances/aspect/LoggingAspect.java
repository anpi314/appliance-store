package com.epam.rd.autocode.assessment.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class LoggingAspect {
    @Around("@annotation(logEvent)")
    public Object logMethodExecution(ProceedingJoinPoint pjp, LogEvent logEvent) throws Throwable {
        String methodName = pjp.getSignature().getName();
        String className = pjp.getTarget().getClass().getSimpleName();
        String username = getCurrentUsername();

        log.info(" [{}] Starting: {}.{} - User: {} - Args: {}",
                logEvent.value(), className, methodName, username,
                Arrays.toString(pjp.getArgs()));

        long startTime = System.currentTimeMillis();

        try {
            Object result = pjp.proceed();
            long duration = System.currentTimeMillis() - startTime;

            log.info(" [{}] Success: {}.{} - User: {} - Time: {}ms",
                    logEvent.value(), className, methodName, username, duration);
            return result;

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;

            log.error(" [{}] Error: {}.{} - User: {} - Time: {}ms - Error: {}",
                    logEvent.value(), className, methodName, username, duration, e.getMessage());
            throw e;
        }
    }

    private String getCurrentUsername() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            return auth != null && auth.isAuthenticated() ? auth.getName() : "anonymous";
        } catch (Exception e) {
            return "system";
        }
    }
}
