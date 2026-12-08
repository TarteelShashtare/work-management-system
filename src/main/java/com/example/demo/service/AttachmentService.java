
package com.example.demo.service;

import com.example.demo.dto.AttachmentResponse;
import com.example.demo.entity.Attachment;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.AttachmentRepository;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    private final Path uploadDirectory =
            Paths.get("uploads").toAbsolutePath().normalize();

    public AttachmentService(
            AttachmentRepository attachmentRepository,
            TaskRepository taskRepository,
            UserRepository userRepository) {

        this.attachmentRepository = attachmentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // Upload a file
    public AttachmentResponse uploadFile(Long taskId, MultipartFile file)
            throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        String originalFileName =
                StringUtils.cleanPath(file.getOriginalFilename());

        if (originalFileName.isBlank()) {
            throw new IllegalArgumentException("Invalid file name");
        }

        originalFileName = originalFileName.substring(
                originalFileName.lastIndexOf("/") + 1);

        String storedFileName =
                UUID.randomUUID() + "_" + originalFileName;

        Files.createDirectories(uploadDirectory);

        Path destination = uploadDirectory
                .resolve(storedFileName)
                .normalize();

        if (!destination.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        Files.copy(file.getInputStream(), destination);

        try {
            Attachment attachment = new Attachment();

            attachment.setFileName(originalFileName);
            attachment.setStoredFileName(storedFileName);
            attachment.setFileType(file.getContentType());
            attachment.setFilePath(destination.toString());
            attachment.setTask(task);
            attachment.setUploadedBy(user);

            return mapToResponse(
                    attachmentRepository.save(attachment));

        } catch (RuntimeException e) {
            Files.deleteIfExists(destination);
            throw e;
        }
    }

    // View task attachments
    @Transactional(readOnly = true)
    public List<AttachmentResponse> getTaskAttachments(Long taskId) {

        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task not found");
        }

        return attachmentRepository.findByTaskId(taskId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get file path for download
    @Transactional(readOnly = true)
    public Path getAttachmentFile(Long attachmentId) {

        Attachment attachment = findAttachment(attachmentId);

        Path filePath = Paths.get(attachment.getFilePath())
                .toAbsolutePath()
                .normalize();

        if (!Files.exists(filePath)) {
            throw new ResourceNotFoundException("File not found");
        }

        return filePath;
    }

    // Get attachment information
    @Transactional(readOnly = true)
    public AttachmentResponse getAttachment(Long attachmentId) {

        return mapToResponse(findAttachment(attachmentId));
    }

    // Delete attachment
    public void deleteAttachment(Long attachmentId) throws IOException {

        Attachment attachment = findAttachment(attachmentId);

        Path filePath = Paths.get(attachment.getFilePath());

        Files.deleteIfExists(filePath);

        attachmentRepository.delete(attachment);
    }

    private Attachment findAttachment(Long id) {

        return attachmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Attachment not found"));
    }

    private AttachmentResponse mapToResponse(Attachment attachment) {

        return new AttachmentResponse(
                attachment.getId(),
                attachment.getFileName(),
                attachment.getFileType(),
                attachment.getTask().getId(),
                attachment.getUploadedBy().getId(),
                attachment.getUploadedBy().getName(),
                attachment.getCreatedAt()
        );
    }
}
