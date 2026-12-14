package diary.file.impl;

import diary.common.entity.file.dto.ImageReferenceBindDTO;
import diary.common.entity.file.dto.ImageReferenceItemDTO;
import diary.common.exception.ConflictException;
import diary.common.exception.ParamIllegalException;
import diary.file.entity.mq.po.FileMqOutboxPO;
import diary.file.entity.po.ImagePO;
import diary.file.entity.po.ImageReferencePO;
import diary.file.entity.po.ThumbnailPO;
import diary.file.enums.ImageBoundStatusEnum;
import diary.file.enums.ImageBusinessTypeEnum;
import diary.file.enums.ImageStatusEnum;
import diary.file.enums.ImageUsageTypeEnum;
import diary.file.enums.ThumbnailStatusEnum;
import diary.file.mapper.FileMqOutboxMapper;
import diary.file.mapper.ImageMapper;
import diary.file.mapper.ImageReferenceMapper;
import diary.file.mapper.ThumbnailMapper;
import diary.file.mq.outbox.ImageUploadedOutboxFactory;
import diary.file.service.ImageReferenceService;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static diary.file.consts.FileMqProtocolConst.IMAGE_UPLOADED_EVENT_TYPE;

@Service
@RequiredArgsConstructor
public class ImageReferenceServiceImpl implements ImageReferenceService {
    private final ImageReferenceMapper referenceMapper;
    private final ImageMapper imageMapper;
    private final ThumbnailMapper thumbnailMapper;
    private final FileMqOutboxMapper outboxMapper;
    private final ImageUploadedOutboxFactory outboxFactory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int bind(ImageReferenceBindDTO request, Long userId) {
        validateRequest(request, userId);
        ImageBusinessTypeEnum businessType = parseBusinessType(request.getBusinessType());
        Map<Long, ImageUsageTypeEnum> requested = normalizeReferences(request.getReferences());
        validateCoverRule(businessType, requested);

        List<ImagePO> images = imageMapper.selectImageStatusesByIdsAndUserId(
                requested.keySet().stream().toList(), userId
        );
        Map<Long, ImagePO> imageById = images.stream()
                .collect(Collectors.toMap(ImagePO::getId, image -> image));
        if (imageById.size() != requested.size()
                || images.stream().anyMatch(image -> !Objects.equals(image.getStatus(), ImageStatusEnum.READY.getCode()))) {
            throw new ConflictException("引用图片不存在、不属于当前用户或尚未READY");
        }

        int bound = 0;
        for (Map.Entry<Long, ImageUsageTypeEnum> entry : requested.entrySet()) {
            Long imageId = entry.getKey();
            String usageType = entry.getValue().name();
            ImageReferencePO existing = referenceMapper.selectExact(
                    userId, imageId, businessType.name(), request.getBusinessId(), usageType
            );
            if (existing == null) {
                try {
                    if (referenceMapper.insert(ImageReferencePO.builder()
                            .id(MyUtils.getPrimaryKey())
                            .userId(userId)
                            .imageId(imageId)
                            .businessType(businessType.name())
                            .businessId(request.getBusinessId())
                            .usageType(usageType)
                            .build()) != 1) {
                        throw new IllegalStateException("图片引用写入失败, imageId=" + imageId);
                    }
                } catch (DuplicateKeyException exception) {
                    throw new ConflictException("该业务封面或图片引用已存在");
                }
            }
            bound++;
        }

        Set<Long> imageIds = requested.keySet();
        Integer imageUpdated = imageMapper.updateIsBound(
                imageIds, userId, ImageBoundStatusEnum.BOUND.name()
        );
        if (!Objects.equals(imageUpdated, imageIds.size())) {
            throw new ConflictException("图片绑定状态更新数量不一致");
        }
        thumbnailMapper.updateBoundStatusByImageIds(imageIds, userId, ImageBoundStatusEnum.BOUND.name());

        for (Map.Entry<Long, ImageUsageTypeEnum> entry : requested.entrySet()) {
            if (entry.getValue() == ImageUsageTypeEnum.COVER) {
                ensureThumbnailOutbox(imageById.get(entry.getKey()));
            }
        }
        return bound;
    }

    private void ensureThumbnailOutbox(ImagePO image) {
        ThumbnailPO thumbnail = thumbnailMapper.selectByImageIdAndUserId(image.getId(), image.getUserId());
        if (thumbnail != null && Objects.equals(thumbnail.getStatus(), ThumbnailStatusEnum.READY.getCode())) {
            return;
        }
        FileMqOutboxPO existing = outboxMapper.selectByImageIdAndEventType(image.getId(), IMAGE_UPLOADED_EVENT_TYPE);
        if (existing == null && outboxMapper.insert(outboxFactory.create(image)) != 1) {
            throw new IllegalStateException("封面缩略图事件写入失败, imageId=" + image.getId());
        }
    }

    private void validateRequest(ImageReferenceBindDTO request, Long userId) {
        if (request == null || userId == null || request.getBusinessId() == null || request.getBusinessId() <= 0
                || request.getBusinessType() == null || request.getReferences() == null
                || request.getReferences().isEmpty()) {
            throw new ParamIllegalException("图片引用参数不完整");
        }
    }

    private ImageBusinessTypeEnum parseBusinessType(String value) {
        try {
            return ImageBusinessTypeEnum.valueOf(value);
        } catch (RuntimeException exception) {
            throw new ParamIllegalException("不支持的业务类型: " + value);
        }
    }

    private Map<Long, ImageUsageTypeEnum> normalizeReferences(List<ImageReferenceItemDTO> references) {
        Map<Long, ImageUsageTypeEnum> result = new LinkedHashMap<>();
        for (ImageReferenceItemDTO reference : references) {
            if (reference == null || reference.getImageId() == null || reference.getImageId() <= 0
                    || reference.getUsageType() == null) {
                throw new ParamIllegalException("图片引用项不完整");
            }
            ImageUsageTypeEnum usageType;
            try {
                usageType = ImageUsageTypeEnum.valueOf(reference.getUsageType());
            } catch (IllegalArgumentException exception) {
                throw new ParamIllegalException("不支持的图片用途: " + reference.getUsageType());
            }
            if (result.putIfAbsent(reference.getImageId(), usageType) != null) {
                throw new ParamIllegalException("同一图片不能在一次请求中重复引用");
            }
        }
        return result;
    }

    private void validateCoverRule(ImageBusinessTypeEnum businessType, Map<Long, ImageUsageTypeEnum> references) {
        long coverCount = references.values().stream().filter(value -> value == ImageUsageTypeEnum.COVER).count();
        if (coverCount != 1) {
            throw new ParamIllegalException("每个记录或足迹必须且只能指定一张封面");
        }
        if (businessType == ImageBusinessTypeEnum.FOOTPRINT && references.size() != 1) {
            throw new ParamIllegalException("足迹只能引用一张封面图片");
        }
    }
}
