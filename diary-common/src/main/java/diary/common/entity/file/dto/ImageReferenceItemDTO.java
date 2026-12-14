package diary.common.entity.file.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageReferenceItemDTO {
    private Long imageId;
    private String usageType;
}
