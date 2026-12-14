package diary.record.entity.po;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RecordPO {
    private Long id;

    private Long coupleId;

    private String workerId;

    private String clientReqId;

    private String address;

    private String cityName;

    private String description;

    private Integer moodIndex;

    private LocalDateTime eventTime;

    private String sha256;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
