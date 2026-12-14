package diary.footprint.service;

import diary.footprint.entity.dto.FootPrintDTO;
import diary.footprint.entity.vo.InsertStatusVO;

public interface FootPrintAddService {
    InsertStatusVO addFootPrint(FootPrintDTO footPrintDTO, Long userId);
}
