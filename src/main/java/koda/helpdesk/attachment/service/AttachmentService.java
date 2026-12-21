package koda.helpdesk.attachment.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import koda.helpdesk.attachment.dto.AttachmentResponse;
import koda.helpdesk.attachment.model.AttachmentDownload;

public interface AttachmentService {
  AttachmentResponse upload(Long ticketId, Long commentId, MultipartFile file, String currentUsername);

  List<AttachmentResponse> getByTicketId(Long ticketId, String currentUsername);

  AttachmentDownload download(Long ticketId, Long attachmentId, String currentUsername);
}