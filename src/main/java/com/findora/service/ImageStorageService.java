package com.findora.service;

import com.findora.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Stores item photos on disk using generated filenames. User-supplied names are never used,
 * which prevents path traversal and filename collisions.
 */
@Service
public class ImageStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp");

    private final Path storageLocation;
    private final long maxFileSize;

    public ImageStorageService(
            @Value("${findora.storage.location:./data/uploads}") String storageLocation,
            @Value("${findora.storage.max-file-size:5242880}") long maxFileSize) {
        this.storageLocation = Path.of(storageLocation).toAbsolutePath().normalize();
        this.maxFileSize = maxFileSize;
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("Please choose an image to upload");
        }
        if (file.getSize() > maxFileSize) {
            throw ApiException.badRequest("Image must be smaller than " + (maxFileSize / 1024 / 1024) + " MB");
        }

        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw ApiException.badRequest("Only JPG, JPEG, PNG and WEBP images are allowed");
        }

        String extension = detectExtension(file, contentType);
        String filename = UUID.randomUUID() + "." + extension;
        Path destination = storageLocation.resolve(filename).normalize();
        if (!destination.getParent().equals(storageLocation)) {
            throw ApiException.badRequest("Invalid image path");
        }

        try {
            Files.createDirectories(storageLocation);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw ApiException.badRequest("Could not store the uploaded image");
        }
        return "/uploads/" + filename;
    }

    public Path get(String imagePath) {
        if (imagePath == null || !imagePath.startsWith("/uploads/")) {
            return null;
        }
        String filename = imagePath.substring("/uploads/".length());
        if (filename.isBlank() || filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            return null;
        }
        Path file = storageLocation.resolve(filename).normalize();
        return file.getParent().equals(storageLocation) && Files.isRegularFile(file) ? file : null;
    }

    /** Checks magic bytes so a renamed script cannot be uploaded as an image. */
    private static String detectExtension(MultipartFile file, String contentType) {
        try (InputStream input = file.getInputStream()) {
            byte[] header = new byte[12];
            int read = input.read(header);
            if (read < 4) {
                throw ApiException.badRequest("Image file is invalid");
            }
            if ((header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) {
                return "jpg";
            }
            if (read >= 8 && (header[0] & 0xFF) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G') {
                return "png";
            }
            if (read >= 12 && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                    && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
                return "webp";
            }
        } catch (IOException exception) {
            throw ApiException.badRequest("Could not read the uploaded image");
        }
        throw ApiException.badRequest("Image file is invalid or unsupported");
    }
}
