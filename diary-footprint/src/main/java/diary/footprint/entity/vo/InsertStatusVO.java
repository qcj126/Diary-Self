package diary.footprint.entity.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InsertStatusVO {
    private Integer affectRow;
    private String msg;
    private String clientReqId;
}
