package diary.common.entity.ledger;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class LedgerGroupVO {
    /** 分类ID、付款人或趋势日期。 */
    private String key;
    /** 支出金额。 */
    private BigDecimal value;
}
