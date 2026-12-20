package koda.helpdesk.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import koda.helpdesk.common.interceptor.HandlerLoggingInterceptor;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfiguration implements WebMvcConfigurer {
  private final CorsProperties corsProperties;
  private final HandlerLoggingInterceptor handlerLoggingInterceptor;

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/api/**")
        .allowedOrigins(corsProperties.allowedOrigins().toArray(String[]::new))
        .allowedMethods(corsProperties.allowedMethods().toArray(String[]::new))
        .allowedHeaders(corsProperties.allowedHeaders().toArray(String[]::new))
        .exposedHeaders(corsProperties.exposedHeaders().toArray(String[]::new))
        .allowCredentials(corsProperties.allowCredentials())
        .maxAge(corsProperties.maxAgeSeconds());
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(handlerLoggingInterceptor).addPathPatterns("/api/**");
  }

}
