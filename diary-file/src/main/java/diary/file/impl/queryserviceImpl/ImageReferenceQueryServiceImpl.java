package diary.file.impl.queryserviceImpl;

import diary.common.exception.CustomException;
import diary.common.exception.ParamIllegalException;
import diary.file.enums.ImageBusinessTypeEnum;
import diary.file.entity.po.ImageReferencePO;
import diary.file.mapper.ImageReferenceMapper;
import diary.file.service.queryurlservice.ImageReferenceQueryService;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ImageReferenceQueryServiceImpl implements ImageReferenceQueryService {
    private final ImageReferenceMapper referenceMapper;

    @Override
    public boolean checkDeleteAllowed(Long imageId, String businessType, Long businessId, Long userId) {
        MyUtils.check().notNull(imageId, "imageId").notEmpty(businessType, "businessType")
                .notNull(businessId, "businessId").notNull(userId, "userId");
        if (imageId <= 0 || businessId <= 0) {
            throw new ParamIllegalException("图片ID和业务ID必须大于0");
        }
        try {
            ImageBusinessTypeEnum.valueOf(businessType);
        } catch (IllegalArgumentException exception) {
            throw new ParamIllegalException("不支持的图片业务类型");
        }
        List<ImageReferencePO> references = referenceMapper.selectReferences(
                businessId, businessType, userId, List.of(imageId));
        if (references != null && !references.isEmpty()) {
            throw new CustomException("此图片存在其余引用，禁止删除！");
        }
        return true;
    }
}
