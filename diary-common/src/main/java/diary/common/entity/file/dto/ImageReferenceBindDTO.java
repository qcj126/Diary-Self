package diary.common.entity.file.dto;

import lombok.Data;

import java.util.List;

@Data
public class ImageReferenceBindDTO {
    private String businessType;
    private Long businessId;
    private List<ImageReferenceItemDTO> references;
}
