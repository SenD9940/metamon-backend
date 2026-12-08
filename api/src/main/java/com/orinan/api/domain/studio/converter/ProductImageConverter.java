package com.orinan.api.domain.studio.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.studio.controller.model.ProductImageModels;
import com.orinan.db.studio.ProductImageEntity;
import com.orinan.db.studio.ProductImageRepository;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;

@Converter
public class ProductImageConverter {

    public ProductImageModels.Summary toResponse(ProductImageRepository.Summary image) {
        return new ProductImageModels.Summary(image.getId(), image.getName(), image.getCreatedAt());
    }

    public ProductImageModels.Summary toResponse(ProductImageEntity image) {
        return new ProductImageModels.Summary(image.getId(), image.getName(), image.getCreatedAt());
    }

    public ProductImageModels.Image toImage(ProductImageEntity image) {
        return new ProductImageModels.Image(image.getImageData(), MediaType.parseMediaType(image.getContentType()));
    }

    public ProductImageEntity toEntity(Long workspaceId, Long userId, String name, byte[] data, MediaType contentType) {
        return ProductImageEntity.builder().workspaceId(workspaceId).createdBy(userId).name(name)
                .imageData(data).contentType(contentType.toString()).createdAt(LocalDateTime.now()).build();
    }
}
