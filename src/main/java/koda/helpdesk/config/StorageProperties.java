package koda.helpdesk.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(
    String uploadDir,
    long maxFileSizeBytes,
    List<String> allowedExtensions,
    List<String> allowedMimeTypes) {
}
