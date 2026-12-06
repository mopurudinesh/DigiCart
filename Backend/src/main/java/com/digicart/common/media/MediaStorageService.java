package com.digicart.common.media;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.digicart.catalog.service.CatalogProblem;

@Service
public class MediaStorageService {
    private final Path directory;

    public MediaStorageService(@Value("${digicart.media.directory:${user.home}/.digicart/media}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public String saveReviewMedia(MultipartFile file) {
        if (file == null || file.isEmpty()) throw invalid("Choose a photo or video file to upload.");
        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        String extension = switch (type) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";
            case "video/mp4" -> "mp4";
            case "video/webm" -> "webm";
            case "video/quicktime" -> "mov";
            default -> throw invalid("Use JPG, PNG, WebP or GIF photos, or MP4, WebM or MOV videos.");
        };
        long limit = extension.equals("mp4") || extension.equals("webm") || extension.equals("mov")
                ? 25L * 1024 * 1024 : 8L * 1024 * 1024;
        if (file.getSize() > limit) throw invalid("Photos must be 8 MB or smaller and videos 25 MB or smaller.");
        String name = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(directory);
            Path target = directory.resolve(name).normalize();
            if (!target.getParent().equals(directory)) throw invalid("Invalid media file name.");
            try (var input = file.getInputStream()) { Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING); }
            return "/api/media/" + name;
        } catch (IOException ex) {
            throw new CatalogProblem(HttpStatus.INTERNAL_SERVER_ERROR, "MEDIA_STORAGE_FAILED", "The media file could not be saved.");
        }
    }

    public Path find(String name) {
        if (name == null || !name.matches("[a-f0-9-]{36}\\.(jpg|png|webp|gif|mp4|webm|mov)")) return null;
        Path file = directory.resolve(name).normalize();
        return file.getParent().equals(directory) && Files.isRegularFile(file) ? file : null;
    }

    public String contentType(Path file) {
        String name = file.getFileName().toString();
        if (name.endsWith(".jpg")) return "image/jpeg";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".webp")) return "image/webp";
        if (name.endsWith(".gif")) return "image/gif";
        if (name.endsWith(".mp4")) return "video/mp4";
        if (name.endsWith(".webm")) return "video/webm";
        return "video/quicktime";
    }

    private static CatalogProblem invalid(String message) {
        return new CatalogProblem(HttpStatus.BAD_REQUEST, "INVALID_MEDIA", message);
    }
}
