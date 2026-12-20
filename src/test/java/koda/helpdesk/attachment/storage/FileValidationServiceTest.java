package koda.helpdesk.attachment.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.apache.tika.Tika;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import koda.helpdesk.attachment.storage.FileValidationService.ValidatedFile;
import koda.helpdesk.config.StorageProperties;
import koda.helpdesk.exception.BusinessRuleException;

class FileValidationServiceTest {

  private FileValidationService validationService;

  @BeforeEach
  void setUp() {
    StorageProperties props = new StorageProperties(
        "./target/test-uploads",
        5 * 1024 * 1024L,
        List.of("pdf", "png", "jpg", "jpeg", "txt"),
        List.of("application/pdf", "image/png", "image/jpeg", "text/plain"));
    validationService = new FileValidationService(props, new Tika());
  }

  @Test
  void validate_validPlainTextFile_succeeds() {
    MockMultipartFile file = new MockMultipartFile(
        "file",
        "error-log.txt",
        "text/plain",
        "2026-12-12 ERROR Connection timeout".getBytes(StandardCharsets.UTF_8));

    ValidatedFile result = validationService.validate(file);

    assertEquals("error-log.txt", result.cleanOriginalFilename());
    assertEquals("txt", result.extension());
    assertEquals("text/plain", result.detectedMimeType());
  }

  @Test
  void validate_renamedExecutableAsPdf_throwsMismatchOrInvalidContent() {
    // Header MZ (Windows EXE) yang disamarkan dengan ekstensi .pdf
    byte[] fakePdfBytes = new byte[] { 0x4D, 0x5A, (byte) 0x90, 0x00, 0x03, 0x00, 0x00, 0x00 };
    MockMultipartFile spoofedFile = new MockMultipartFile(
        "file",
        "invoice-palsu.pdf",
        "application/pdf",
        fakePdfBytes);

    BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> validationService.validate(spoofedFile));
    assertTrue(
        ex.getCode().equals("INVALID_FILE_CONTENT") || ex.getCode().equals("FILE_EXTENSION_MISMATCH"));
  }

  @Test
  void validate_pathTraversalFilename_throwsInvalidFilename() {
    MockMultipartFile maliciousFile = new MockMultipartFile(
        "file",
        "../../evil.txt",
        "text/plain",
        "hello".getBytes(StandardCharsets.UTF_8));

    BusinessRuleException ex = assertThrows(BusinessRuleException.class,
        () -> validationService.validate(maliciousFile));
    assertEquals("INVALID_FILENAME", ex.getCode());
  }

  @Test
  void validate_emptyFile_throwsEmptyFile() {
    MockMultipartFile emptyFile = new MockMultipartFile("file", "empty.txt", "text/plain", new byte[0]);

    BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> validationService.validate(emptyFile));
    assertEquals("EMPTY_FILE", ex.getCode());
  }
}