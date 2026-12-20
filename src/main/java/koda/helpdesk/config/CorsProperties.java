package koda.helpdesk.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(
		List<String> allowedOrigins,
		List<String> allowedMethods,
		List<String> allowedHeaders,
		List<String> exposedHeaders,
		boolean allowCredentials,
		long maxAgeSeconds) {
	public CorsProperties {
		allowedOrigins = allowedOrigins != null ? allowedOrigins
				: List.of("http://localhost:3000", "http://localhost:5173");
		allowedMethods = allowedMethods != null ? allowedMethods
				: List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
		allowedHeaders = allowedHeaders != null ? allowedHeaders
				: List.of("Content-Type", "Authorization", "X-Correlation-ID");
		exposedHeaders = exposedHeaders != null ? exposedHeaders : List.of("X-Correlation-ID", "Content-Disposition");
		maxAgeSeconds = maxAgeSeconds > 0 ? maxAgeSeconds : 3600L;
	}
}
