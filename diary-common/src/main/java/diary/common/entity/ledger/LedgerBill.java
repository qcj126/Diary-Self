package diary.common.entity.ledger;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LedgerBill {
    /** 账单ID，新增时由服务端生成。 */
    private Long id;
    /** 情侣ID，账本范围由接口查询参数 coupleId 指定。 */
    private Long coupleId;
    /** 记账日期。 */
    private LocalDate date;
    /** 分类ID。 */
    private String tagId;
    /** 消费事项。 */
    private String title;
    /** 付款人称呼。 */
    private String payer;
    /** 支付方式。 */
    private String payment;
    /** 金额，最多两位小数。 */
    private BigDecimal amount;
    /** 收支类型：expense 支出，income 收入。 */
    private String type;
    /** 备注，可清空。 */
    private String note;
    /** 创建时间。 */
    private LocalDateTime createTime;
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
