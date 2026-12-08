
package com.example.demo.controller;

import com.example.demo.dto.AttachmentResponse;
import com.example.demo.service.AttachmentService;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    // Upload file
    @PostMapping(
            value = "/tasks/{taskId}/attachments",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<AttachmentResponse> uploadFile(
            @PathVariable Long taskId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        return ResponseEntity.status(201)
                .body(attachmentService.uploadFile(taskId, file));
    }

    // View task attachments
    @GetMapping("/tasks/{taskId}/attachments")
    public ResponseEntity<List<AttachmentResponse>> getTaskAttachments(
            @PathVariable Long taskId) {

        return ResponseEntity.ok(
                attachmentService.getTaskAttachments(taskId));
    }

    // Download file
    @GetMapping("/attachments/{id}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long id) throws IOException {

        AttachmentResponse attachment =
                attachmentService.getAttachment(id);

        Path filePath = attachmentService.getAttachmentFile(id);

        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                attachment.getFileName() + "\""
                )
                .body(resource);
    }

    // Delete attachment
    @DeleteMapping("/attachments/{id}")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable Long id) throws IOException {

        attachmentService.deleteAttachment(id);

        return ResponseEntity.noContent().build();
    }
}


