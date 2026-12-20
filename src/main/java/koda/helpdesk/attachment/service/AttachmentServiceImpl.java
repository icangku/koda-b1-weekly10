// package koda.helpdesk.attachment.service;

// import java.time.Instant;
// import java.util.List;
// import java.util.UUID;

// import org.springframework.core.io.Resource;
// import org.springframework.stereotype.Service;
// import org.springframework.web.multipart.MultipartFile;

// import koda.helpdesk.attachment.dto.AttachmentResponse;
// import koda.helpdesk.attachment.model.AttachmentDownload;
// import koda.helpdesk.attachment.model.TicketAttachment;
// import koda.helpdesk.attachment.repository.AttachmentRepository;
// import koda.helpdesk.attachment.storage.FileStorageService;
// import koda.helpdesk.attachment.storage.FileValidationService;
// import koda.helpdesk.attachment.storage.FileValidationService.ValidatedFile;
// import koda.helpdesk.exception.ResourceNotFoundException;
// import koda.helpdesk.ticket.repository.TicketRepository;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;

// @Slf4j
// @Service
// @RequiredArgsConstructor
// public class AttachmentServiceImpl implements AttachmentService {

// private final TicketRepository ticketRepository;
// private final AttachmentRepository attachmentRepository;
// private final FileValidationService fileValidationService;
// private final FileStorageService fileStorageService;

// @Override
// public AttachmentResponse upload(Long ticketId, MultipartFile file) {
// if (!ticketRepository.existsById(ticketId)) {
// throw new ResourceNotFoundException("Ticket not found with id: " + ticketId);
// }

// ValidatedFile validated = fileValidationService.validate(file);
// String storedFilename = fileStorageService.store(file,
// validated.extension());

// TicketAttachment attachment = TicketAttachment.builder()
// .id(UUID.randomUUID().toString())
// .ticketId(ticketId)
// .originalFilename(validated.cleanOriginalFilename())
// .storedFilename(storedFilename)
// .contentType(validated.detectedMimeType())
// .sizeBytes(validated.sizeBytes())
// .uploadedAt(Instant.now())
// .build();

// TicketAttachment saved = attachmentRepository.save(attachment);
// log.info("Uploaded attachment id={} ticketId={} mime={} size={}B",
// saved.getId(), ticketId, saved.getContentType(), saved.getSizeBytes());

// return AttachmentResponse.from(saved);
// }

// @Override
// public List<AttachmentResponse> getByTicketId(Long ticketId) {
// if (!ticketRepository.existsById(ticketId)) {
// throw new ResourceNotFoundException("Ticket not found with id: " + ticketId);
// }
// return attachmentRepository.findByTicketId(ticketId).stream()
// .map(AttachmentResponse::from)
// .toList();
// }

// @Override
// public AttachmentDownload download(String attachmentId) {
// TicketAttachment metadata = attachmentRepository.findById(attachmentId)
// .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with
// id: " + attachmentId));

// Resource resource =
// fileStorageService.loadAsResource(metadata.getStoredFilename());
// return new AttachmentDownload(metadata, resource);
// }

// @Override
// public void delete(String attachmentId) {
// TicketAttachment metadata = attachmentRepository.findById(attachmentId)
// .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with
// id: " + attachmentId));

// fileStorageService.deleteIfExists(metadata.getStoredFilename());
// attachmentRepository.deleteById(attachmentId);
// log.info("Deleted attachment id={} ticketId={}", attachmentId,
// metadata.getTicketId());
// }
// }