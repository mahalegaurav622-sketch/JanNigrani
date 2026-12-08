
package com.jannigrani.jannigrani.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class UploadService {

    private final Path uploadDirectory = Path.of("uploads")
            .toAbsolutePath()
            .normalize();

    private static final long MAX_PHOTO_SIZE = 10 * 1024 * 1024;
    private static final long MAX_VIDEO_SIZE = 50 * 1024 * 1024;

    private static final Set<String> PHOTO_TYPES =
            Set.of("jpg", "jpeg", "png", "webp");

    private static final Set<String> VIDEO_TYPES =
            Set.of("mp4", "webm", "mov");

    public String savePhoto(MultipartFile file) {
        return saveFile(file, PHOTO_TYPES, MAX_PHOTO_SIZE, "photo");
    }

    public String saveVideo(MultipartFile file) {
        return saveFile(file, VIDEO_TYPES, MAX_VIDEO_SIZE, "video");
    }

    private String saveFile(
            MultipartFile file,
            Set<String> allowedTypes,
            long maxSize,
            String folderName) {

        if (file == null || file.isEmpty()) {
            return null;
        }

        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException(
                    folderName + " file size limit exceeded."
            );
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || !originalName.contains(".")) {
            throw new IllegalArgumentException("Invalid file name.");
        }

        String extension = originalName.substring(
                originalName.lastIndexOf('.') + 1
        ).toLowerCase();

        if (!allowedTypes.contains(extension)) {
            throw new IllegalArgumentException(
                    "Unsupported " + folderName + " file type."
            );
        }

        try {
            String contentType = file.getContentType();

            if (contentType != null) {
                boolean validType = folderName.equals("photo")
                        ? contentType.startsWith("image/")
                        : contentType.startsWith("video/");

                if (!validType) {
                    throw new IllegalArgumentException(
                            "Invalid " + folderName + " content type."
                    );
                }
            }

            Path targetDirectory = uploadDirectory.resolve("complaints")
                    .resolve(folderName)
                    .normalize();

            Files.createDirectories(targetDirectory);

            String newFileName = UUID.randomUUID() + "." + extension;

            Path targetPath = targetDirectory.resolve(newFileName)
                    .normalize();

            if (!targetPath.startsWith(targetDirectory)) {
                throw new IllegalArgumentException("Invalid file path.");
            }

            Files.copy(file.getInputStream(), targetPath);

            return "complaints/" + folderName + "/" + newFileName;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to save " + folderName + " file.", e
            );
        }
    }
}

