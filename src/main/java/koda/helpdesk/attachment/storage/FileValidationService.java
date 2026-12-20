package koda.helpdesk.attachment.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import koda.helpdesk.config.StorageProperties;
import koda.helpdesk.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileValidationService {

  private static final Map<String, Set<String>> EXTENSION_MIME_MAP = Map.of(
      "pdf", Set.of("application/pdf"),
      "png", Set.of("image/png"),
      "jpg", Set.of("image/jpeg"),
      "jpeg", Set.of("image/jpeg"),
      "txt", Set.of("text/plain"));

  private final StorageProperties storageProperties;
  private final Tika tika;

  public ValidatedFile validate(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new BusinessRuleException("EMPTY_FILE", "Uploaded file must not be empty");
    }

    if (file.getSize() > storageProperties.maxFileSizeBytes()) {
      throw new BusinessRuleException(
          "FILE_TOO_LARGE",
          "File size exceeds maximum limit of " + storageProperties.maxFileSizeBytes() + " bytes");
    }

    String rawFilename = file.getOriginalFilename();
    if (!StringUtils.hasText(rawFilename)) {
      throw new BusinessRuleException("INVALID_FILENAME", "Original filename is missing");
    }

    // Bersihkan nama file dan tolak karakter path traversal
    String cleanFilename = StringUtils.cleanPath(rawFilename);
    if (cleanFilename.contains("..") || cleanFilename.contains("/") || cleanFilename.contains("\\")) {
      throw new BusinessRuleException("INVALID_FILENAME", "Filename contains invalid path sequence");
    }

    String extension = extractExtension(cleanFilename);
    if (!storageProperties.allowedExtensions().contains(extension)) {
      throw new BusinessRuleException("UNSUPPORTED_FILE_TYPE", "File extension is not allowed: ." + extension);
    }

    String detectedMimeType = detectActualMimeType(file);
    if (!storageProperties.allowedMimeTypes().contains(detectedMimeType)) {
      throw new BusinessRuleException(
          "INVALID_FILE_CONTENT",
          "Detected file content type is not allowed: " + detectedMimeType);
    }

    // Pastikan ekstensi file cocok dengan isi/signature sebenarnya (mencegah file
    // rename spoofing)
    Set<String> expectedMimes = EXTENSION_MIME_MAP.getOrDefault(extension, Set.of());
    if (!expectedMimes.contains(detectedMimeType)) {
      throw new BusinessRuleException(
          "FILE_EXTENSION_MISMATCH",
          "File extension ." + extension + " does not match actual content type " + detectedMimeType);
    }

    // Validasi struktur konten tambahan
    validateContentStructure(file, extension);

    return new ValidatedFile(cleanFilename, extension, detectedMimeType, file.getSize());
  }

  private String detectActualMimeType(MultipartFile file) {
    try (InputStream is = file.getInputStream()) {
      // Deteksi murni dari byte stream tanpa mengandalkan nama ekstensi
      return tika.detect(is).toLowerCase(Locale.ROOT);
    } catch (IOException ex) {
      throw new BusinessRuleException("FILE_READ_ERROR", "Unable to inspect uploaded file content");
    }
  }

  private void validateContentStructure(MultipartFile file, String extension) {
    try {
      byte[] bytes = file.getBytes();
      if ("pdf".equals(extension)) {
        String header = new String(bytes, 0, Math.min(bytes.length, 5), StandardCharsets.US_ASCII);
        if (!"%PDF-".equals(header)) {
          throw new BusinessRuleException("INVALID_FILE_STRUCTURE", "Invalid PDF header signature");
        }
      } else if ("txt".equals(extension)) {
        for (byte b : bytes) {
          if (b == 0x00) {
            throw new BusinessRuleException("INVALID_FILE_STRUCTURE", "Binary null byte detected in text file");
          }
        }
      }
    } catch (IOException ex) {
      throw new BusinessRuleException("FILE_READ_ERROR", "Unable to verify file structure");
    }
  }

  private String extractExtension(String filename) {
    int lastDot = filename.lastIndexOf('.');
    if (lastDot < 0 || lastDot == filename.length() - 1) {
      throw new BusinessRuleException("INVALID_FILENAME", "File must have a valid extension");
    }
    return filename.substring(lastDot + 1).toLowerCase(Locale.ROOT);
  }

  public record ValidatedFile(
      String cleanOriginalFilename,
      String extension,
      String detectedMimeType,
      long sizeBytes) {
  }
}