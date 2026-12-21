package koda.helpdesk.attachment.model;

import org.springframework.core.io.Resource;

public record AttachmentDownload(
    Resource resource,
    String originalFilename,
    String contentType) {
}