// package koda.helpdesk.attachment.controller;

// import java.net.URI;
// import java.nio.charset.StandardCharsets;
// import java.util.List;

// import org.springframework.core.io.Resource;
// import org.springframework.http.ContentDisposition;
// import org.springframework.http.HttpHeaders;
// import org.springframework.http.MediaType;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.DeleteMapping;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestPart;
// import org.springframework.web.bind.annotation.RestController;
// import org.springframework.web.multipart.MultipartFile;
// import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// import io.swagger.v3.oas.annotations.Operation;
// import io.swagger.v3.oas.annotations.tags.Tag;
// import koda.helpdesk.attachment.dto.AttachmentResponse;
// import koda.helpdesk.attachment.model.AttachmentDownload;
// import koda.helpdesk.attachment.service.AttachmentService;
// import lombok.RequiredArgsConstructor;

// @RestController
// @RequestMapping("/api")
// @RequiredArgsConstructor
// @Tag(name = "Attachments", description = "Secure ticket file attachment
// upload and download")
// public class AttachmentController {

// private final AttachmentService attachmentService;

// @PostMapping(value = "/tickets/{ticketId}/attachments", consumes =
// MediaType.MULTIPART_FORM_DATA_VALUE)
// @Operation(summary = "Upload an attachment to a ticket")
// public ResponseEntity<AttachmentResponse> upload(
// @PathVariable Long ticketId,
// @RequestPart("file") MultipartFile file) {
// AttachmentResponse created = attachmentService.upload(ticketId, file);
// URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
// .path("/api/attachments/{id}/download")
// .buildAndExpand(created.id())
// .toUri();
// return ResponseEntity.created(location).body(created);
// }

// @GetMapping("/tickets/{ticketId}/attachments")
// @Operation(summary = "List attachments of a ticket")
// public ResponseEntity<List<AttachmentResponse>> listByTicket(@PathVariable
// Long ticketId) {
// return ResponseEntity.ok(attachmentService.getByTicketId(ticketId));
// }

// @GetMapping("/attachments/{attachmentId}/download")
// @Operation(summary = "Download attachment by identifier")
// public ResponseEntity<Resource> download(@PathVariable String attachmentId) {
// AttachmentDownload download = attachmentService.download(attachmentId);
// ContentDisposition disposition = ContentDisposition.attachment()
// .filename(download.metadata().getOriginalFilename(), StandardCharsets.UTF_8)
// .build();

// return ResponseEntity.ok()
// .contentType(MediaType.parseMediaType(download.metadata().getContentType()))
// .contentLength(download.metadata().getSizeBytes())
// .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
// .body(download.resource());
// }

// @DeleteMapping("/attachments/{attachmentId}")
// @Operation(summary = "Delete an attachment")
// public ResponseEntity<Void> delete(@PathVariable String attachmentId) {
// attachmentService.delete(attachmentId);
// return ResponseEntity.noContent().build();
// }
// }
