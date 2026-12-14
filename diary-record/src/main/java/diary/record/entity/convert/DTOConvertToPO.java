package diary.record.entity.convert;

import diary.record.entity.dto.RecordDTO;
import diary.record.entity.po.RecordPO;

import java.util.UUID;

public class DTOConvertToPO {
    public static RecordPO convertToPO(RecordDTO dto) {
        return RecordPO.builder()
                .id(dto.getId())
                .coupleId(dto.getCoupleId())
                .clientReqId(dto.getClientReqId())
                .address(dto.getAddress())
                .cityName(dto.getCityName())
                .description(dto.getDescription())
                .moodIndex(dto.getMoodIndex())
                .eventTime(dto.getEventTime())
                .versionId(dto.getVersionId())
                .workerId("diary-record-" + UUID.randomUUID())
                .build();
    }
}
