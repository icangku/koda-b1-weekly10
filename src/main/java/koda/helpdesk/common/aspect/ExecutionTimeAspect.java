package koda.helpdesk.common.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Component
public class ExecutionTimeAspect {
  @Around("@annotation(koda.helpdesk.common.aspect.TrackExecutionTime) || execution(* koda.helpdesk..service..*(..))")
  public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
    long startMs = System.nanoTime();
    String target = joinPoint.getSignature().toShortString();
    try {
      return joinPoint.proceed();
    } finally {
      long elapsedMs = (System.nanoTime() - startMs) / 1_000_000;
      log.debug("Service execution {} completed in {}ms", target, elapsedMs);
    }
  }
}
