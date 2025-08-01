package com.sajal.invertory_service.infrastructure.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {

    @Around("execution(* com.sajal.invertory_service.domain.service.*.*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger logger = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        String methodName = joinPoint.getSignature().getName();
        
        try {
            logger.debug("Entering method: {}", methodName);
            Object result = joinPoint.proceed();
            logger.debug("Exiting method: {}", methodName);
            return result;
        } catch (Exception e) {
            logger.error("Error in method {}: {}", methodName, e.getMessage(), e);
            throw e;
        }
    }
}
