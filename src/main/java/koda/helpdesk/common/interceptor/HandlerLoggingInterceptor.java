package koda.helpdesk.common.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class HandlerLoggingInterceptor implements HandlerInterceptor {
  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    if (handler instanceof HandlerMethod handlerMethod) {
      log.debug("Dispatching {} {} to {} {}",
          request.getMethod(),
          request.getRequestURI(),
          handlerMethod.getBeanType().getSimpleName(),
          handlerMethod.getMethod().getName());
    }
    return true;
  }
}
