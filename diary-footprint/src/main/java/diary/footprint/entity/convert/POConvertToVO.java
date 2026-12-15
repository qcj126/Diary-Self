package diary.footprint.entity.convert;

import diary.footprint.entity.po.FootPrintPO;
import diary.footprint.entity.vo.FootPrintVO;

public class POConvertToVO {
    public static FootPrintVO convertToVO(FootPrintPO po) {
        return FootPrintVO.builder()
                .id(po.getId())
                .coupleId(po.getCoupleId())
                .siteName(po.getSiteName())
                .address(po.getAddress())
                .longitude(po.getLongitude())
                .latitude(po.getLatitude())
                .provinceName(po.getProvinceName())
                .cityName(po.getCityName())
                .visitTime(po.getVisitTime())
                .imageId(po.getImageId())
                .versionId(po.getVersionId())
                .createTime(po.getCreateTime())
                .updateTime(po.getUpdateTime())
                .build();
    }
}
