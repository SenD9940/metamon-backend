package com.orinan.api.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;

@Slf4j
@Aspect
@Component
public class ExecutionTimeAop {

    private final ThreadLocal<Deque<Long>> startTimes =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Pointcut("execution(* com.orinan.api..*.*(..))")
    private void apiMethods() {
    }

    @Before("apiMethods()")
    public void logStart(JoinPoint joinPoint) {
        log.info("START {}", methodName(joinPoint));
        startTimes.get().push(System.nanoTime());
    }

    @After("apiMethods()")
    public void logEnd(JoinPoint joinPoint) {
        long end = System.nanoTime();
        Deque<Long> times = startTimes.get();
        double elapsedMs = (end - times.pop()) / 1_000_000.0;

        if (times.isEmpty()) {
            startTimes.remove();
        }

        log.info("END   {} {} ms", methodName(joinPoint), elapsedMs);
    }

    private String methodName(JoinPoint joinPoint) {
        var signature = joinPoint.getSignature();
        return signature.getDeclaringType().getSimpleName() + "." + signature.getName();
    }
}
