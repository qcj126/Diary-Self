package diary.record.entity.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class RecordVO {
    private Long id;
    private Long coupleId;
    private String address;
    private String cityName;
    private String description;
    private Integer moodIndex;
    private LocalDateTime eventTime;
    private List<Long> imageIds;
    private Integer versionId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
