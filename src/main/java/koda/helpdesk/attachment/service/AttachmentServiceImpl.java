package koda.helpdesk.attachment.service;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import koda.helpdesk.attachment.dto.AttachmentResponse;
import koda.helpdesk.attachment.model.AttachmentDownload;
import koda.helpdesk.attachment.repository.AttachmentRepository;
import koda.helpdesk.attachment.storage.FileStorageService;
import koda.helpdesk.attachment.storage.FileValidationService;
import koda.helpdesk.attachment.storage.FileValidationService.ValidatedFile;
import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import koda.helpdesk.team.repository.SupportTeamMemberRepository;
import koda.helpdesk.ticket.entity.Ticket;
import koda.helpdesk.ticket.entity.TicketAttachment;
import koda.helpdesk.ticket.entity.TicketComment;
import koda.helpdesk.ticket.repository.TicketCommentRepository;
import koda.helpdesk.ticket.repository.TicketRepository;
import koda.helpdesk.user.entity.User;
import koda.helpdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl implements AttachmentService {

  private final AttachmentRepository attachmentRepository;
  private final TicketRepository ticketRepository;
  private final TicketCommentRepository commentRepository;
  private final UserRepository userRepository;
  private final SupportTeamMemberRepository teamMemberRepository;
  private final FileValidationService fileValidationService;
  private final FileStorageService fileStorageService;

  @Override
  @Transactional
  public AttachmentResponse upload(Long ticketId, Long commentId, MultipartFile file, String currentUsername) {
    User uploader = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyTicketAccess(ticket, uploader);

    TicketComment comment = null;
    if (commentId != null) {
      comment = commentRepository.findById(commentId)
          .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));
      if (!comment.getTicket().getId().equals(ticket.getId())) {
        throw new BusinessRuleException("INVALID_COMMENT", "Comment does not belong to this ticket");
      }
      if (Boolean.TRUE.equals(comment.getIsInternal()) && !canViewInternal(ticket, uploader)) {
        throw new AccessDeniedException("You cannot attach files to an internal note");
      }
    }

    // Validasi extension, ukuran, MIME type, filename, dan Apache Tika (Weekly 9)
    ValidatedFile validated = fileValidationService.validate(file);
    String storedFilename = fileStorageService.store(file, validated.extension());
    String checksum = computeSha256(file);

    TicketAttachment attachment = TicketAttachment.builder()
        .ticket(ticket)
        .comment(comment)
        .uploadedBy(uploader)
        .originalFilename(file.getOriginalFilename())
        .storedFilename(storedFilename)
        .storagePath(storedFilename) // relatif terhadap upload-dir agar aman dari path traversal
        .contentType(validated.detectedMimeType())
        .fileExtension(validated.extension())
        .fileSize(file.getSize())
        .checksum(checksum)
        .build();

    TicketAttachment saved = attachmentRepository.save(attachment);
    log.info("Uploaded attachment id={} ticketId={} storedFilename={}", saved.getId(), ticketId, storedFilename);
    return AttachmentResponse.from(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public List<AttachmentResponse> getByTicketId(Long ticketId, String currentUsername) {
    User viewer = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyTicketAccess(ticket, viewer);

    boolean allowInternal = canViewInternal(ticket, viewer);

    return attachmentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
        .filter(
            att -> allowInternal || att.getComment() == null || !Boolean.TRUE.equals(att.getComment().getIsInternal()))
        .map(AttachmentResponse::from)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public AttachmentDownload download(Long ticketId, Long attachmentId, String currentUsername) {
    User viewer = findActiveUser(currentUsername);
    Ticket ticket = findTicket(ticketId);
    verifyTicketAccess(ticket, viewer);

    TicketAttachment attachment = attachmentRepository.findByIdAndTicketId(attachmentId, ticketId)
        .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with id: " + attachmentId));

    if (attachment.getComment() != null
        && Boolean.TRUE.equals(attachment.getComment().getIsInternal())
        && !canViewInternal(ticket, viewer)) {
      throw new AccessDeniedException("You do not have permission to download attachments from internal notes");
    }

    Resource resource = fileStorageService.loadAsResource(attachment.getStoredFilename());
    return new AttachmentDownload(resource, attachment.getOriginalFilename(), attachment.getContentType());
  }

  // --- Helpers ---
  private User findActiveUser(String username) {
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    if (!Boolean.TRUE.equals(user.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_USER", "User account is inactive");
    }
    return user;
  }

  private Ticket findTicket(Long ticketId) {
    return ticketRepository.findById(ticketId)
        .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
  }

  private void verifyTicketAccess(Ticket ticket, User user) {
    boolean isRequester = ticket.getRequester().getId().equals(user.getId());
    if (!isRequester && !canViewInternal(ticket, user)) {
      throw new AccessDeniedException("You do not have permission to access attachments for this ticket");
    }
  }

  private boolean canViewInternal(Ticket ticket, User user) {
    boolean isTeamMember = teamMemberRepository.existsBySupportTeamIdAndUserIdAndIsActiveTrue(
        ticket.getSupportTeam().getId(), user.getId());
    boolean isAdmin = user.getUserRoles().stream()
        .anyMatch(ur -> "ADMIN".equals(ur.getRole().getCode()));
    return isTeamMember || isAdmin;
  }

  private String computeSha256(MultipartFile file) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(file.getBytes());
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException | IOException e) {
      throw new IllegalStateException("Failed to compute file checksum", e);
    }
  }
}