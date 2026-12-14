package diary.record.impl;

import diary.common.exception.ConflictException;
import diary.common.exception.NullResultException;
import diary.common.exception.ParamIllegalException;
import diary.record.entity.convert.DTOConvertToPO;
import diary.record.entity.dto.RecordDTO;
import diary.record.entity.po.RecordPO;
import diary.record.mapper.RecordMapper;
import diary.record.service.RecordUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static diary.record.consts.RecordConst.ADDRESS_LENGTH;
import static diary.record.consts.RecordConst.CITYNAME_LENGTH;

/** 共同记录基础字段修改；图片和缩略图关联由独立流程维护。 */
@Service
@RequiredArgsConstructor
public class RecordUpdateServiceImpl implements RecordUpdateService {
    private final RecordMapper recordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateRecord(RecordDTO recordDTO) {
        validateParams(recordDTO);

        RecordPO toPO = DTOConvertToPO.convertToPO(recordDTO);
        RecordPO existing = recordMapper.selectRecordByIdAndCoupleId(toPO);
        if (existing == null) {
            throw new NullResultException(
                    "查询到的记录为空，记录id：" + recordDTO.getId()
                            + "，情侣id：" + recordDTO.getCoupleId()
            );
        }

        int affectedRows = recordMapper.updateRecord(toPO);
        if (affectedRows != 1) {
            throw new ConflictException("记录已被其他操作修改，请刷新后重试");
        }
        return "数据更新成功";
    }

    private void validateParams(RecordDTO dto) {
        if (dto == null) {
            throw new ParamIllegalException("记录参数不能为空");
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

        validateOptionalText(dto.getAddress(), "详细地址", ADDRESS_LENGTH);
        validateOptionalText(dto.getCityName(), "城市名称", CITYNAME_LENGTH);
        if (dto.getDescription() != null && dto.getDescription().isBlank()) {
            throw new ParamIllegalException("记录事件描述不能为空字符串");
        }

        if (dto.getAddress() == null
                && dto.getCityName() == null
                && dto.getDescription() == null
                && dto.getMoodIndex() == null
                && dto.getEventTime() == null) {
            throw new ParamIllegalException("至少需要修改一个基础字段");
        }
    }

    private void validateOptionalText(String value, String fieldName, int maxLength) {
        if (value == null) {
            return;
        }
        if (value.isBlank()) {
            throw new ParamIllegalException(fieldName + "不能为空字符串");
        }
        if (value.trim().length() > maxLength) {
            throw new ParamIllegalException(fieldName + "不能超过" + maxLength + "个字符");
        }
    }
}
