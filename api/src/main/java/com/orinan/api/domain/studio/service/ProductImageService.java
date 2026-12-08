package com.orinan.api.domain.studio.service;

import com.orinan.db.studio.ProductImageEntity;
import com.orinan.db.studio.ProductImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductImageService {

    private final ProductImageRepository repository;

    public List<ProductImageRepository.Summary> list(Long workspaceId) {
        return repository.findSummaries(workspaceId);
    }

    public Optional<ProductImageEntity> find(Long id, Long workspaceId) {
        return repository.findByIdAndWorkspaceId(id, workspaceId);
    }

    public ProductImageEntity save(ProductImageEntity image) {
        return repository.save(image);
    }
}
