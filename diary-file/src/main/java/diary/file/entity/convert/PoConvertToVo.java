package diary.file.entity.convert;

import diary.file.entity.po.ImagePO;
import diary.file.entity.vo.ImageUploadStatusVO;
import diary.file.enums.FileMqOutboxStatusEnum;
import diary.file.enums.ImageStatusEnum;

public class PoConvertToVo {
    public static ImageUploadStatusVO convertToImageUploadStatusVO(ImagePO po) {
        ImageStatusEnum imageStatusEnum = ImageStatusEnum.fromCode(po.getStatus());
        return ImageUploadStatusVO.builder()
                .imageId(po.getId())
                .status(imageStatusEnum.name())
                .statusCode(po.getStatus())
                .terminal(imageStatusEnum.isTerminal())
                .success(imageStatusEnum.isSuccess())
                .description(imageStatusEnum.getDescription())
                .build();
    }
}
