package diary.record.impl;

import diary.common.exception.ConflictException;
import diary.common.exception.NullResultException;
import diary.common.exception.ParamIllegalException;
import diary.record.entity.convert.DTOConvertToPO;
import diary.record.entity.dto.RecordDTO;
import diary.record.entity.po.RecordPO;
import diary.record.mapper.RecordImageMapper;
import diary.record.mapper.RecordMapper;
import diary.record.service.RecordDeleteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecordDeleteServiceImpl implements RecordDeleteService {
    private final RecordMapper recordMapper;
    private final RecordImageMapper recordImageMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deleteRecord(RecordDTO recordDTO) {
        validateParams(recordDTO);
        RecordPO recordPO = DTOConvertToPO.convertToPO(recordDTO);
        if (recordMapper.selectRecordByIdAndCoupleId(recordPO) == null) {
            throw new NullResultException("记录不存在或不属于指定情侣关系");
        }

        recordImageMapper.deleteByRecordIdAndCoupleId(recordPO.getId(), recordPO.getCoupleId());
        if (recordMapper.deleteRecord(recordPO) != 1) {
            throw new ConflictException("记录已被其他操作修改，请刷新后重试");
        }
        return "记录删除成功";
    }

    private void validateParams(RecordDTO dto) {
        if (dto == null) {
            throw new ParamIllegalException("删除参数不能为空");
        }
        if (dto.getId() == null || dto.getId() <= 0) {
            throw new ParamIllegalException("记录ID必须大于0");
        }
        if (dto.getCoupleId() == null || dto.getCoupleId() <= 0) {
            throw new ParamIllegalException("情侣关系ID必须大于0");
        }
        if (dto.getVersionId() == null || dto.getVersionId() < 0) {
            throw new ParamIllegalException("版本号不能为空且不能小于0");
        }
    }
}
