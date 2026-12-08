package com.orinan.api.domain.studio.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.studio.controller.model.ProductImageModels;
import com.orinan.api.domain.studio.converter.ProductImageConverter;
import com.orinan.api.domain.studio.error.DraftErrorCode;
import com.orinan.api.domain.studio.service.ProductImageService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

@Business
@RequiredArgsConstructor
public class ProductImageBusiness {

    private static final long MAX_BYTES = 8 * 1024 * 1024;
    private static final int MAX_EDGE = 4096;

    private final WorkspaceAccess access;
    private final ProductImageService images;
    private final ProductImageConverter converter;

    @Transactional(readOnly = true)
    public List<ProductImageModels.Summary> list(String email, Long workspaceId) {
        access.requireMember(email, workspaceId);
        return images.list(workspaceId).stream().map(converter::toResponse).toList();
    }

    @Transactional
    public ProductImageModels.Summary add(String email, Long workspaceId, MultipartFile file) {
        var owner = access.lockMember(email, workspaceId);
        if (file.isEmpty() || file.getSize() > MAX_BYTES) throw invalid();
        try {
            byte[] bytes = file.getBytes();
            var contentType = imageType(bytes);
            var name = file.getOriginalFilename();
            name = name == null ? "" : name.replace('\\', '/');
            name = name.substring(name.lastIndexOf('/') + 1).replaceAll("\\p{Cntrl}", "").trim();
            if (name.isEmpty()) name = "제품 이미지";
            name = name.substring(0, name.offsetByCodePoints(0, Math.min(100, name.codePointCount(0, name.length()))));
            return converter.toResponse(images.save(converter.toEntity(workspaceId, owner.getUserEntity().getId(), name, bytes, contentType)));
        } catch (IOException exception) {
            throw invalid();
        }
    }

    @Transactional(readOnly = true)
    public ProductImageModels.Image image(String email, Long workspaceId, Long id) {
        access.requireMember(email, workspaceId);
        return reference(workspaceId, id);
    }

    @Transactional(readOnly = true)
    public ProductImageModels.Image reference(Long workspaceId, Long id) {
        return converter.toImage(images.find(id, workspaceId)
                .orElseThrow(() -> new ApiException(DraftErrorCode.PRODUCT_IMAGE_NOT_FOUND)));
    }

    private MediaType imageType(byte[] bytes) throws IOException {
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw invalid();
            var reader = readers.next();
            try {
                var type = switch (reader.getFormatName().toLowerCase(Locale.ROOT)) {
                    case "jpeg", "jpg" -> MediaType.IMAGE_JPEG;
                    case "png" -> MediaType.IMAGE_PNG;
                    default -> throw invalid();
                };
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > MAX_EDGE || height > MAX_EDGE) throw invalid();
                return type;
            } finally {
                reader.dispose();
            }
        }
    }

    private ApiException invalid() {
        return new ApiException(DraftErrorCode.INVALID_PRODUCT_IMAGE);
    }
}
