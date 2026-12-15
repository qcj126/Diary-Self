package diary.footprint.service;

import diary.footprint.entity.vo.FootPrintVO;

import java.util.List;

public interface FootPrintQueryService {
    List<FootPrintVO> queryFootPrint(Integer pageIndex, Integer pageSize, Long coupleId);

    FootPrintVO queryFootPrintDetail(Long id, Long coupleId);
}
