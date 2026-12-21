package koda.helpdesk.attachment.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import koda.helpdesk.attachment.dto.AttachmentResponse;
import koda.helpdesk.attachment.model.AttachmentDownload;
import koda.helpdesk.attachment.service.AttachmentService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tickets/{ticketId}/attachments")
@RequiredArgsConstructor
public class AttachmentController {

  private final AttachmentService attachmentService;

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<AttachmentResponse> upload(
      @PathVariable Long ticketId,
      @RequestParam(required = false) Long commentId,
      @RequestParam("file") MultipartFile file,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(attachmentService.upload(ticketId, commentId, file, jwt.getSubject()));
  }

  @GetMapping
  public ResponseEntity<List<AttachmentResponse>> getByTicketId(
      @PathVariable Long ticketId,
      @AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(attachmentService.getByTicketId(ticketId, jwt.getSubject()));
  }

  @GetMapping("/{attachmentId}/download")
  public ResponseEntity<Resource> download(
      @PathVariable Long ticketId,
      @PathVariable Long attachmentId,
      @AuthenticationPrincipal Jwt jwt) {
    AttachmentDownload download = attachmentService.download(ticketId, attachmentId, jwt.getSubject());
    ContentDisposition disposition = ContentDisposition.attachment()
        .filename(download.originalFilename())
        .build();

    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(download.contentType()))
        .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
        .body(download.resource());
  }
}