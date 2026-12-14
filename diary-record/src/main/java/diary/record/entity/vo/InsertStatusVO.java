package diary.record.entity.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InsertStatusVO {
    private Integer affectRecordRow;
    private Integer affectRecordImageRow;
    private String msg;
    private String clientReqId;
}
