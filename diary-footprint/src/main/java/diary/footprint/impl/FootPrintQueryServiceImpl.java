package diary.footprint.impl;

import diary.common.exception.NullResultException;
import diary.footprint.entity.convert.POConvertToVO;
import diary.footprint.entity.po.FootPrintPO;
import diary.footprint.entity.vo.FootPrintVO;
import diary.footprint.mapper.FootPrintMapper;
import diary.footprint.service.FootPrintQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class FootPrintQueryServiceImpl implements FootPrintQueryService {
    private final FootPrintMapper footPrintMapper;

    @Override
    public List<FootPrintVO> queryFootPrint(Integer pageIndex, Integer pageSize, Long coupleId) {
        if (pageIndex < 1) pageIndex = 1;
        if (pageSize < 1) pageSize = 10;
        Integer offset = (pageIndex - 1) * pageSize;
        List<FootPrintPO> poList = footPrintMapper.queryFootPrintPage(offset, pageSize, coupleId);
        if (poList.isEmpty()) {
            throw new NullResultException("查询的数据不存在");
        }
        List<FootPrintVO> footPrintVOS = new ArrayList<>();
        for (FootPrintPO po : poList) {
            footPrintVOS.add(POConvertToVO.convertToVO(po));
        }
        return footPrintVOS;
    }
}
