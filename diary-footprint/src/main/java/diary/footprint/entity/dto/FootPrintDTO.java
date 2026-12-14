package diary.footprint.entity.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 创建或更新恋爱足迹地点的参数。 */
@Data
@Builder
public class FootPrintDTO {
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

    // 版本号
    private Integer versionId;
}
