
package com.jannigrani.jannigrani.controller;

import com.jannigrani.jannigrani.entity.Complaint;
import com.jannigrani.jannigrani.entity.Role;
import com.jannigrani.jannigrani.entity.User;
import com.jannigrani.jannigrani.repository.ComplaintRepository;
import com.jannigrani.jannigrani.service.UserService;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

@Controller
@RequestMapping("/complaints")
public class EvidenceController {

    private final ComplaintRepository complaintRepository;
    private final UserService userService;

    private final Path uploadDirectory = Path.of("uploads")
            .toAbsolutePath()
            .normalize();

    public EvidenceController(
            ComplaintRepository complaintRepository,
            UserService userService) {

        this.complaintRepository = complaintRepository;
        this.userService = userService;
    }

    @GetMapping("/evidence/{complaintId}/{type}")
    public ResponseEntity<Resource> viewEvidence(
            @PathVariable Long complaintId,
            @PathVariable String type,
            org.springframework.security.core.Authentication authentication)
            throws IOException {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElse(null);

        if (complaint == null) {
            return ResponseEntity.notFound().build();
        }

        User currentUser = userService.findByUsername(authentication.getName())
                .orElse(null);

        if (currentUser == null) {
            return ResponseEntity.status(403).build();
        }

        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        boolean isCitizenOwner =
                complaint.getCitizen() != null
                        && Objects.equals(
                        complaint.getCitizen().getId(),
                        currentUser.getId()
                );

        boolean isAssignedDepartment =
                currentUser.getRole() == Role.DEPARTMENT
                        && complaint.getAssignedDepartment() != null
                        && Objects.equals(
                        complaint.getAssignedDepartment().getId(),
                        currentUser.getId()
                );

        if (!isAdmin && !isCitizenOwner && !isAssignedDepartment) {
            return ResponseEntity.status(403).build();
        }

        String storedPath;

        if ("photo".equals(type)) {
            storedPath = complaint.getPhotoPath();
        } else if ("video".equals(type)) {
            storedPath = complaint.getVideoPath();
        } else {
            return ResponseEntity.badRequest().build();
        }

        if (storedPath == null || storedPath.isBlank()) {
            return ResponseEntity.notFound().build();
        }

        Path filePath = uploadDirectory.resolve(storedPath)
                .normalize();

        if (!filePath.startsWith(uploadDirectory)
                || !Files.isRegularFile(filePath)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(filePath);

        MediaType mediaType = contentType != null
                ? MediaType.parseMediaType(contentType)
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + resource.getFilename() + "\""
                )
                .body(resource);
    }
}

