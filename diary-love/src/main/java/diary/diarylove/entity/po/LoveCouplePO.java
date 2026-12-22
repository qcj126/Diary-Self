package diary.diarylove.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 恋爱关系持久化对象。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoveCouplePO {
    private Long id;
    private Long ownerUserId;
    private Long partnerUserId;
    private String partnerName;
    /** 关联 user 表查询的创建者用户名，不写入 love_couple。 */
    private String ownerUsername;
    /** 关联 user 表查询的伴侣用户名，不写入 love_couple。 */
    private String partnerUsername;
    private String startDate;
    private Integer status;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
