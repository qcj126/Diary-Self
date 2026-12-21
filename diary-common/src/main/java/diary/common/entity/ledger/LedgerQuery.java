package diary.common.entity.ledger;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Data
public class LedgerQuery {
    /** 页码，从1开始，默认1。 */
    private Integer pageIndex;
    /** 每页条数，默认10，最多100。 */
    private Integer pageSize;
    /** 事项或备注关键字。 */
    private String keyword;
    /** 开始日期，含当天。 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;
    /** 结束日期，含当天。 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
    /** 分类ID。 */
    private String tagId;
    /** 付款人。 */
    private String payer;
    /** 收支类型。 */
    private String type;
    /** 排序字段：date或amount。 */
    private String sortBy;
    /** 排序方向：asc或desc。 */
    private String direction;
}
