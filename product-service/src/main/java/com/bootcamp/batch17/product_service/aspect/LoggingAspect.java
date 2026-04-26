package com.bootcamp.batch17.product_service.aspect;

import com.bootcamp.batch17.product_service.config.filter.servlet.CachedBodyHttpServletRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LoggingAspect {
    private final ObjectMapper objectMapper;

    @Around("execution(* com.bootcamp.batch17.product_service.controller.*.*(..))")
    public Object logController(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        HttpServletResponse response = attributes.getResponse();

        String method = request.getMethod();
        String uri = request.getRequestURI();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        long start = System.currentTimeMillis();

        log.info("Incoming Request ->> method: [{}], path: {}, class: {}.{}, Starting {}ms", method, uri, className, methodName, start);

        if (request instanceof CachedBodyHttpServletRequest wrapper) {
            String body = wrapper.getContentAsString();
            log.info("Request Body: {}", body);
        }

        long duration = System.currentTimeMillis() - start;
        try {
            Object result = joinPoint.proceed();

            log.info("Outgoing response -> [{}] Success in {}ms", response.getStatus(), duration);

            /*if (result instanceof ResponseEntity<?> responseEntity) {
                Object body = responseEntity.getBody();

                String responseBodyJson = objectMapper.writeValueAsString(body);
                log.info("Response Body (Data Only): {}", responseBodyJson);
            }*/

            return result;
        } catch (Exception e) {
            log.error("Outgoing error -> {} {} | Failed: {} | Time: {}ms", method, uri, e.getMessage(), duration);
            throw e;
        }
    }

    @Around("execution(* com.bootcamp.batch17.product_service.rest.*.*(..))")
    public Object logExternalApi(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.info("External call Starting -> {}.{}", className, methodName);

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - start;

            log.info("External Success -> {}.{} finished in {}ms", className, methodName, duration);
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - start;
            log.error("External Error -> {}.{} failed: {} | Time: {}ms",
                    className, methodName, e.getMessage(), duration);
            throw e;
        }
    }

    @Around("execution(* com.bootcamp.batch17.product_service.repository.*.*(..))")
    public Object logDatabaseAccess(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - start;

            if (duration > 500) {
                log.warn("Slow Query -> {} took {}ms", methodName, duration);
            } else {
                log.info("DB Access -> {} executed in {}ms", methodName, duration);
            }

            return result;
        } catch (Exception e) {
            log.error("DB Error -> {} failed: {}", methodName, e.getMessage());
            throw e;
        }
    }

    @AfterThrowing(pointcut = "execution(* com.bootcamp.batch17.product_service.service.*.*(..))", throwing = "ex")
    public void logServiceException(JoinPoint joinPoint, Exception ex) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.error("Service error -> Method {}.{} failed with args: {} | Message: {}",
                className, methodName, args, ex.getMessage());
    }
}
