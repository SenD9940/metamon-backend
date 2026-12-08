package com.orinan.api.domain.studio.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.studio.controller.model.DraftPreviewRequest;
import com.orinan.api.domain.studio.controller.model.DraftPreviewResponse;
import com.orinan.api.domain.studio.controller.model.DraftRequest;
import com.orinan.api.domain.studio.controller.model.DraftResponse;
import com.orinan.api.domain.studio.converter.DraftConverter;
import com.orinan.api.domain.studio.error.DraftErrorCode;
import com.orinan.api.domain.studio.service.DraftImageService;
import com.orinan.api.domain.studio.service.DraftService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.api.external.openai.client.OpenAiImageClient;
import com.orinan.db.activity.ActivityEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Business
@RequiredArgsConstructor
public class DraftBusiness {

    private final WorkspaceAccess workspaceAccess;
    private final DraftService draftService;
    private final DraftImageService draftImageService;
    private final DraftConverter draftConverter;
    private final ActivityBusiness activityBusiness;
    private final OpenAiImageClient openAiImageClient;
    private final ProductImageBusiness productImages;

    @Transactional(readOnly = true)
    public List<DraftResponse> list(String email, Long workspaceId) {
        workspaceAccess.requireMember(email, workspaceId);
        return draftService.list(workspaceId).stream().map(draftConverter::toResponse).toList();
    }

    public DraftPreviewResponse preview(String email, Long workspaceId, DraftPreviewRequest request) {
        var userId = workspaceAccess.requireMemberId(email, workspaceId);
        var title = request.product().trim();
        var description = request.description().trim();
        var size = switch (request.format()) {
            case SQUARE -> "1024x1024";
            case VERTICAL -> "1024x1536";
            case HORIZONTAL -> "1536x1024";
        };
        var prompt = """
                Create one polished e-commerce advertising image for the product brief below.
                Make the product the central subject with clean lighting and a background suited to its use.
                Compose for the requested canvas size. Leave some open space for separate ad copy.
                Avoid overlaid copy, watermarks, and invented logos.

                Product name: %s
                Product details: %s
                """.formatted(title, description);
        var reference = request.productImageId() == null ? null : productImages.reference(workspaceId, request.productImageId());
        var image = reference == null ? openAiImageClient.generate(prompt, size)
                : openAiImageClient.edit(prompt + "\nUse the uploaded product as the visual reference. Preserve its shape, colors and packaging.",
                size, reference.data(), reference.contentType());
        workspaceAccess.requireMemberId(email, workspaceId);

        var entity = draftConverter.toImage(workspaceId, userId, request.format(), image, LocalDateTime.now().plusMinutes(30));
        entity.setProductImageId(request.productImageId());
        var stored = draftImageService.save(entity);
        var copy = "일상을 채우는 %s%n%s%n지금 만나보세요.".formatted(title, description);
        return new DraftPreviewResponse(title, request.format(), copy, stored.getId());
    }

    @Transactional(readOnly = true)
    public byte[] image(String email, Long workspaceId, Long imageId) {
        var member = workspaceAccess.requireMember(email, workspaceId);
        return draftImageService.findVisibleImage(imageId, workspaceId, member.getUserEntity().getId(), LocalDateTime.now());
    }

    @Transactional
    public DraftResponse save(String email, Long workspaceId, DraftRequest request) {
        var member = workspaceAccess.lockMember(email, workspaceId);
        if (request.imageId() != null) {
            var image = draftImageService.lockCreatedImage(request.imageId(), workspaceId, member.getUserEntity().getId());
            if (image.getFormat() != request.format()) {
                throw new ApiException(DraftErrorCode.FORMAT_MISMATCH);
            }
            var existing = draftService.findByImage(workspaceId, image.getId());
            if (existing.isPresent()) {
                return draftConverter.toResponse(existing.get());
            }
            if (image.getExpiresAt() == null || !image.getExpiresAt().isAfter(LocalDateTime.now())) {
                throw new ApiException(DraftErrorCode.IMAGE_EXPIRED);
            }
            image.setExpiresAt(null);
        }
        var draft = draftService.save(draftConverter.toEntity(workspaceId, request));
        activityBusiness.record(workspaceId, ActivityEntity.Kind.CONTENT, "소재 초안 저장", draft.getTitle());
        return draftConverter.toResponse(draft);
    }
}
