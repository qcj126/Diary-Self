package diary.common.entity.ledger;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class LedgerStatisticsVO {
    /** 统计开始日期。 */
    private LocalDate startDate;
    /** 统计结束日期。 */
    private LocalDate endDate;
    /** 期间收支合计和笔数。 */
    private LedgerSummaryVO summary;
    /** 周/月为日均支出，年为月均支出。 */
    private BigDecimal average;
    /** 最高单笔支出，无支出时为空。 */
    private LedgerBill maxBill;
    /** 分类支出，从高到低。 */
    private List<LedgerGroupVO> categories;
    /** 付款人支出。 */
    private List<LedgerGroupVO> payers;
    /** 趋势，缺失日期由前端补零。 */
    private List<LedgerGroupVO> trend;
}
