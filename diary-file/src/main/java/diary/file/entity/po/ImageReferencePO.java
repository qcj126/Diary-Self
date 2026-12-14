package diary.file.entity.po;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ImageReferencePO {
    private Long id;
    private Long userId;
    private Long imageId;
    private String businessType;
    private Long businessId;
    private String usageType;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
