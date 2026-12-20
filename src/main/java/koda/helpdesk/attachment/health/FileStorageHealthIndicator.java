package koda.helpdesk.attachment.health;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import koda.helpdesk.config.StorageProperties;
import lombok.RequiredArgsConstructor;

@Component("fileStorage")
@RequiredArgsConstructor
public class FileStorageHealthIndicator implements HealthIndicator {

  private final StorageProperties storageProperties;

  @Override
  public Health health() {
    Path path = Paths.get(storageProperties.uploadDir()).toAbsolutePath().normalize();
    if (Files.exists(path) && Files.isDirectory(path) && Files.isWritable(path)) {
      return Health.up()
          .withDetail("directory", path.toString())
          .withDetail("writable", true)
          .build();
    }
    return Health.down()
        .withDetail("directory", path.toString())
        .withDetail("reason", "Upload directory missing or not writable")
        .build();
  }
}