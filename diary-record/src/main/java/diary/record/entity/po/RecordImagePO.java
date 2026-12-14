package diary.record.entity.po;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RecordImagePO {
    private Long id;
    private Long coupleId;
    private Long recordId;
    private Long imageId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
