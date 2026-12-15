package diary.record.entity.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class RecordDTO {
    private Long id;

    private Long coupleId;

    private String clientReqId;

    private String address;

    private String cityName;

    private String description;

    private Integer moodIndex;

    private LocalDateTime eventTime;

    private List<Long> imageIds;

    private List<Long> removeImageIds;

    /** 乐观锁版本号；修改记录时必填。 */
    private Integer versionId;

}
