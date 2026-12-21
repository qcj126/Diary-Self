package diary.common.entity.ledger;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class LedgerSummaryVO {
    /** 支出合计。 */
    private BigDecimal expense;
    /** 收入合计。 */
    private BigDecimal income;
    /** 账单总数。 */
    private long total;
    /** 支出笔数。 */
    private long expenseCount;
}
