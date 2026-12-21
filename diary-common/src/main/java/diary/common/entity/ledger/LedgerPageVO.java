package diary.common.entity.ledger;

import lombok.Data;
import java.util.List;

@Data
public class LedgerPageVO {
    /** 当前页账单。 */
    private List<LedgerBill> records;
    /** 所有筛选结果的汇总。 */
    private LedgerSummaryVO summary;
    /** 存在账单的月份。 */
    private List<String> months;
    /** 当前页。 */
    private int pageIndex;
    /** 每页条数。 */
    private int pageSize;
}
