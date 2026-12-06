package com.digicart.common.media;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.digicart.catalog.service.CatalogProblem;

@RestController
@RequestMapping("/api/media")
public class MediaController {
    public record UploadResponse(List<String> urls) { }
    private final MediaStorageService storage;

    public MediaController(MediaStorageService storage) { this.storage = storage; }

    @PostMapping(path = "/reviews", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CUSTOMER')")
    public UploadResponse uploadReviewMedia(@RequestPart("files") List<MultipartFile> files) {
        if (files == null || files.isEmpty() || files.size() > 4)
            throw new CatalogProblem(HttpStatus.BAD_REQUEST, "INVALID_MEDIA_COUNT", "Attach between one and four media files.");
        long videos = files.stream().filter(file -> file.getContentType() != null && file.getContentType().toLowerCase().startsWith("video/")).count();
        if (videos > 1) throw new CatalogProblem(HttpStatus.BAD_REQUEST, "TOO_MANY_VIDEOS", "Attach one video at most to a review.");
        return new UploadResponse(files.stream().map(storage::saveReviewMedia).toList());
    }

    @GetMapping("/{name:.+}")
    public ResponseEntity<Resource> read(@PathVariable String name) throws IOException {
        Path file = storage.find(name);
        if (file == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(storage.contentType(file)))
                .cacheControl(CacheControl.maxAge(java.time.Duration.ofDays(365)).cachePublic().immutable())
                .header("X-Content-Type-Options", "nosniff")
                .body(new FileSystemResource(file));
    }
}
