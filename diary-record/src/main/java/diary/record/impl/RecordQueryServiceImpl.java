package diary.record.impl;

import diary.common.exception.NullResultException;
import diary.common.exception.ParamIllegalException;
import diary.record.entity.convert.POConvertToVO;
import diary.record.entity.po.RecordImagePO;
import diary.record.entity.po.RecordPO;
import diary.record.entity.vo.RecordVO;
import diary.record.mapper.RecordImageMapper;
import diary.record.mapper.RecordMapper;
import diary.record.service.RecordQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecordQueryServiceImpl implements RecordQueryService {
    private final RecordMapper recordMapper;
    private final RecordImageMapper recordImageMapper;

    @Override
    public RecordVO queryRecordDetail(Long id, Long coupleId) {
        validateIdentity(id, coupleId);
        RecordPO query = RecordPO.builder().id(id).coupleId(coupleId).build();
        RecordPO record = recordMapper.selectRecordByIdAndCoupleId(query);
        if (record == null) {
            throw new NullResultException("记录不存在或不属于指定情侣关系");
        }
        List<Long> imageIds = recordImageMapper.selectByRecordIds(List.of(id), coupleId)
                .stream().map(RecordImagePO::getImageId).toList();
        return POConvertToVO.convertToVO(record, imageIds);
    }

    @Override
    public List<RecordVO> queryRecords(Integer pageIndex, Integer pageSize, Long coupleId) {
        validateCoupleId(coupleId);
        if (pageIndex == null || pageIndex < 1) pageIndex = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;

        int offset = (pageIndex - 1) * pageSize;
        List<RecordPO> records = recordMapper.selectRecordPage(offset, pageSize, coupleId);
        if (records == null || records.isEmpty()) {
            return List.of();
        }
        List<Long> recordIds = records.stream().map(RecordPO::getId).toList();
        Map<Long, List<Long>> imageIdsByRecord = recordImageMapper.selectByRecordIds(recordIds, coupleId)
                .stream()
                .collect(Collectors.groupingBy(
                        RecordImagePO::getRecordId,
                        Collectors.mapping(RecordImagePO::getImageId, Collectors.toList())
                ));
        return records.stream()
                .map(record -> POConvertToVO.convertToVO(
                        record,
                        imageIdsByRecord.getOrDefault(record.getId(), Collections.emptyList())
                ))
                .toList();
    }

    private void validateIdentity(Long id, Long coupleId) {
        if (id == null || id <= 0) {
            throw new ParamIllegalException("记录ID必须大于0");
        }
        validateCoupleId(coupleId);
    }

    private void validateCoupleId(Long coupleId) {
        if (coupleId == null || coupleId <= 0) {
            throw new ParamIllegalException("情侣关系ID必须大于0");
        }
    }
}
