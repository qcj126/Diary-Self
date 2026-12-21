package diary.common.entity.ledger;

import lombok.Data;


@Data
public class LedgerTag {
    /** 分类ID。 */
    private String id;
    /** 分类名称。 */
    private String name;
    /** 分类图标。 */
    private String icon;
    /** 十六进制颜色。 */
    private String color;
    /** 是否为自定义分类。 */
    private boolean custom;
    /** 当前情侣使用此分类的账单数。 */
    private long usageCount;
}
