package com.shop.apiservice.component;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("within(com.shop.apiservice.controller..*)")
    public void controllerPointcut() {
    }

    @Around("controllerPointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        // 1. Log khi Request bắt đầu đi vào Controller
        log.info(">>> Enter: {}.{}() with argument[s] = {}", className, methodName, Arrays.toString(args));

        try {
            // Thực thi hàm gốc (Business Logic)
            Object result = joinPoint.proceed();

            // 2. Log khi kết thúc và trả về kết quả thành công
            long executionTime = System.currentTimeMillis() - start;
            log.info("<<< Exit: {}.{}() with result = {} | Execution time: {}ms",
                    className, methodName, result, executionTime);

            return result;
        } catch (Exception e) {
            // 3. Log nếu có lỗi xảy ra (Exception)
            log.error("!!! Exception in {}.{}(): {}", className, methodName, e.getMessage());
            throw e;
        }
    }
}
