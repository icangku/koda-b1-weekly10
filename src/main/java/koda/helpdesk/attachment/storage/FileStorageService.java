package koda.helpdesk.attachment.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
  String store(MultipartFile file, String extension);

  Resource loadAsResource(String storedFilename);

  void deleteIfExists(String storedFilename);
}
