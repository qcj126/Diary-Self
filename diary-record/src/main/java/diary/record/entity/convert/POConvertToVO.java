package diary.record.entity.convert;

import diary.record.entity.po.RecordPO;
import diary.record.entity.vo.RecordVO;

import java.util.List;

public final class POConvertToVO {
    private POConvertToVO() {
    }

    public static RecordVO convertToVO(RecordPO po, List<Long> imageIds) {
        return RecordVO.builder()
                .id(po.getId())
                .coupleId(po.getCoupleId())
                .address(po.getAddress())
                .cityName(po.getCityName())
                .description(po.getDescription())
                .moodIndex(po.getMoodIndex())
                .eventTime(po.getEventTime())
                .imageIds(imageIds == null ? List.of() : List.copyOf(imageIds))
                .versionId(po.getVersionId())
                .createTime(po.getCreateTime())
                .updateTime(po.getUpdateTime())
                .build();
    }
}
