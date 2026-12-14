package diary.footprint.entity.convert;

import diary.footprint.entity.dto.FootPrintDTO;
import diary.footprint.entity.po.FootPrintPO;

import java.util.UUID;

public class DTOConvertToPO {
    public static FootPrintPO convertToPO(FootPrintDTO footPrintDTO) {
        return FootPrintPO.builder()
                .id(footPrintDTO.getId())
                .coupleId(footPrintDTO.getCoupleId())
                .siteName(footPrintDTO.getSiteName())
                .address(footPrintDTO.getAddress())
                .longitude(footPrintDTO.getLongitude())
                .latitude(footPrintDTO.getLatitude())
                .provinceName(footPrintDTO.getProvinceName())
                .cityName(footPrintDTO.getCityName())
                .visitTime(footPrintDTO.getVisitTime())
                .imageId(footPrintDTO.getImageId())
                .clientReqId(footPrintDTO.getClientReqId())
                .versionId(footPrintDTO.getVersionId())
                .workerId("diary-footprint-" + UUID.randomUUID())
                .build();
    }
}
