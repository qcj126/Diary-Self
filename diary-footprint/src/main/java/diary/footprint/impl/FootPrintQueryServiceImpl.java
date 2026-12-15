package diary.footprint.impl;

import diary.common.exception.NullResultException;
import diary.common.exception.ParamIllegalException;
import diary.footprint.entity.convert.POConvertToVO;
import diary.footprint.entity.po.FootPrintPO;
import diary.footprint.entity.vo.FootPrintVO;
import diary.footprint.mapper.FootPrintMapper;
import diary.footprint.service.FootPrintQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class FootPrintQueryServiceImpl implements FootPrintQueryService {
    private final FootPrintMapper footPrintMapper;

    @Override
    public List<FootPrintVO> queryFootPrint(Integer pageIndex, Integer pageSize, Long coupleId) {
        validateCoupleId(coupleId);
        if (pageIndex == null || pageIndex < 1) pageIndex = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;
        Integer offset = (pageIndex - 1) * pageSize;
        List<FootPrintPO> poList = footPrintMapper.queryFootPrintPage(offset, pageSize, coupleId);
        return poList.stream().map(POConvertToVO::convertToVO).toList();
    }

    @Override
    public FootPrintVO queryFootPrintDetail(Long id, Long coupleId) {
        validateCoupleId(coupleId);
        if (id == null || id <= 0) {
            throw new ParamIllegalException("足迹ID必须大于0");
        }
        FootPrintPO query = FootPrintPO.builder().id(id).coupleId(coupleId).build();
        FootPrintPO po = footPrintMapper.selectFootPrintByIdAndCoupleId(query);
        if (po == null) {
            throw new NullResultException("足迹不存在或不属于指定情侣关系");
        }
        return POConvertToVO.convertToVO(po);
    }

    private void validateCoupleId(Long coupleId) {
        if (coupleId == null || coupleId <= 0) {
            throw new ParamIllegalException("情侣关系ID必须大于0");
        }
    }
}
