package com.digicart.catalog.product.service;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.digicart.catalog.product.entity.ProductImageSearchIndex;
import com.digicart.catalog.product.repository.ProductImageRepository;
import com.digicart.catalog.product.repository.ProductImageSearchIndexRepository;

@Service
public class ProductImageIndexingService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ProductImageIndexingService.class);
    private final ProductImageRepository images;
    private final ProductImageSearchIndexRepository index;
    private final PublicImageFetcher fetcher;
    private final ProductPerceptualHash hasher;

    public ProductImageIndexingService(ProductImageRepository images, ProductImageSearchIndexRepository index,
            PublicImageFetcher fetcher, ProductPerceptualHash hasher) {
        this.images = images;
        this.index = index;
        this.fetcher = fetcher;
        this.hasher = hasher;
    }

    @Scheduled(initialDelay = 10_000, fixedDelay = 60_000)
    public void indexNewCatalogImages() {
        for (var image : images.findAllActiveCatalogImagesForSearch()) {
            var existing = index.findByProductImageId(image.getImageId());
            if (existing.filter(item -> "INDEXED".equals(item.getStatus())).isPresent()) continue;
            if (existing.filter(item -> "FAILED".equals(item.getStatus())
                    && item.getAttemptedAt().isAfter(LocalDateTime.now().minusHours(24))).isPresent()) continue;
            LocalDateTime attemptedAt = LocalDateTime.now();
            try {
                String hash = hasher.fromBytes(fetcher.fetch(image.getImageUrl()));
                index.save(new ProductImageSearchIndex(image.getImageId(), image.getProductId(), hash, "INDEXED", attemptedAt));
            } catch (Exception exception) {
                index.save(new ProductImageSearchIndex(image.getImageId(), image.getProductId(), null, "FAILED", attemptedAt));
                LOGGER.debug("Could not index catalog image {}: {}", image.getImageId(), exception.getMessage());
            }
        }
    }
}
