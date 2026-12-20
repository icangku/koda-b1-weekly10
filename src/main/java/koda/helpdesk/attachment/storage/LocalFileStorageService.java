package koda.helpdesk.attachment.storage;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import koda.helpdesk.config.StorageProperties;
import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocalFileStorageService implements FileStorageService {

  private final StorageProperties storageProperties;
  private Path rootLocation;

  @PostConstruct
  public void init() {
    try {
      this.rootLocation = Paths.get(storageProperties.uploadDir()).toAbsolutePath().normalize();
      Files.createDirectories(this.rootLocation);
      log.info("Initialized attachment storage directory at {}", this.rootLocation);
    } catch (IOException ex) {
      throw new IllegalStateException("Could not initialize storage directory", ex);
    }
  }

  @Override
  public String store(MultipartFile file, String extension) {
    String serverFilename = UUID.randomUUID() + "." + extension;
    Path targetPath = resolveSafePath(serverFilename);

    try (InputStream inputStream = file.getInputStream()) {
      Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
      return serverFilename;
    } catch (IOException ex) {
      throw new BusinessRuleException("STORAGE_WRITE_ERROR", "Failed to store uploaded file");
    }
  }

  @Override
  public Resource loadAsResource(String storedFilename) {
    try {
      Path filePath = resolveSafePath(storedFilename);
      Resource resource = new UrlResource(filePath.toUri());
      if (!resource.exists() || !resource.isReadable()) {
        throw new ResourceNotFoundException("Stored file not found or unreadable");
      }
      return resource;
    } catch (MalformedURLException ex) {
      throw new ResourceNotFoundException("Invalid stored file path");
    }
  }

  @Override
  public void deleteIfExists(String storedFilename) {
    try {
      Path filePath = resolveSafePath(storedFilename);
      Files.deleteIfExists(filePath);
    } catch (IOException ex) {
      log.warn("Failed to delete stored file {}", storedFilename, ex);
    }
  }

  private Path resolveSafePath(String filename) {
    Path resolved = this.rootLocation.resolve(filename).normalize();
    if (!resolved.startsWith(this.rootLocation)) {
      throw new BusinessRuleException("PATH_TRAVERSAL_DETECTED", "Access outside storage directory is forbidden");
    }
    return resolved;
  }
}