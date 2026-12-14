package diary.footprint.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 恋爱足迹地点持久化对象。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FootPrintPO {
    // 主键id
    private Long id;

    // 情侣关系id
    private Long coupleId;

    // 地点名称
    private String siteName;

    // 详细地址
    private String address;

    // 经度
    private BigDecimal longitude;

    // 纬度
    private BigDecimal latitude;

    // 省份
    private String provinceName;

    // 城市
    private String cityName;

    // 到访日期
    private LocalDateTime visitTime;

    // 图片id
    private Long imageId;

    // 幂等请求code
    private String clientReqId;

    // 应用实例id
    private String workerId;

    // sha256检测内容一致
    private String sha256;

    // 版本id
    private Integer versionId;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
