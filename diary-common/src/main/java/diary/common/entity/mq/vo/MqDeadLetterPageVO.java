package diary.common.entity.mq.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** 死信分页查询结果。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MqDeadLetterPageVO {
    /** 当前页记录。 */
    private List<MqDeadLetterItemVO> records;
    /** 符合条件的总记录数。 */
    private Long total;
    /** 从 0 开始的页码。 */
    private Integer pageNum;
    /** 每页数量。 */
    private Integer pageSize;
}
