package diary.record.impl;

import diary.common.auth.CurrentUser;
import diary.common.entity.file.dto.ImageReferenceBindDTO;
import diary.common.entity.file.dto.ImageReferenceItemDTO;
import diary.common.exception.ConflictException;
import diary.common.exception.CustomException;
import diary.common.exception.NullResultException;
import diary.common.exception.ParamIllegalException;
import diary.common.result.ApiResponse;
import diary.record.entity.convert.DTOConvertToPO;
import diary.record.entity.dto.RecordDTO;
import diary.record.entity.po.RecordImagePO;
import diary.record.entity.po.RecordPO;
import diary.record.feignclient.FileFeignClient;
import diary.record.mapper.RecordImageMapper;
import diary.record.mapper.RecordMapper;
import diary.record.service.RecordUpdateService;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static diary.record.consts.RecordConst.ADDRESS_LENGTH;
import static diary.record.consts.RecordConst.CITYNAME_LENGTH;

/** 共同记录基础字段修改；图片和缩略图关联由独立流程维护。 */
@Service
@RequiredArgsConstructor
public class RecordUpdateServiceImpl implements RecordUpdateService {
    private final RecordMapper recordMapper;
    private final RecordImageMapper recordImageMapper;
    private final FileFeignClient feignClient;
    private final CurrentUser currentUser;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @GlobalTransactional(name = "record-update-global-transaction", rollbackFor = Exception.class, timeoutMills = 30_000)
    public String updateRecord(RecordDTO recordDTO) {
        // 修改图片时，若image列表有标记，那么查看此imageIds有无其他服务的引用，无则执行update，有则返回提示信息。
        validateParams(recordDTO);

        RecordPO toPO = DTOConvertToPO.convertToPO(recordDTO);
        RecordPO existing = recordMapper.selectRecordByIdAndCoupleId(toPO);
        if (existing == null) {
            throw new NullResultException("查询到的记录为空，记录id：" + recordDTO.getId() + "，情侣id：" + recordDTO.getCoupleId());
        }

        int affectedRows = recordMapper.updateRecord(toPO);
        if (affectedRows != 1) {
            throw new ConflictException("记录已被其他操作修改，请刷新后重试");
        }

        // 解绑并删除图片
        List<Long> removeImageIds = recordDTO.getRemoveImageIds();
        if (removeImageIds != null && !removeImageIds.isEmpty()) {
            int deleteRecordImageCnt = recordImageMapper.deleteByRecordIdAndImageIds(removeImageIds, existing.getId(), existing.getCoupleId());
            if (deleteRecordImageCnt != removeImageIds.size()) {
                throw new CustomException("记录图片删除条数与入参条数不一致");
            }
            ImageReferenceBindDTO request = new ImageReferenceBindDTO();
            request.setBusinessType("RECORD");
            request.setBusinessId(existing.getId());
            List<ImageReferenceItemDTO> itemDTOs = new ArrayList<>(removeImageIds.size());
            for (Long removeId : removeImageIds) {
                ImageReferenceItemDTO itemDTO = new ImageReferenceItemDTO();
                itemDTO.setImageId(removeId);
                itemDTOs.add(itemDTO);
            }
            request.setReferences(itemDTOs);
            ApiResponse<Integer> response = feignClient.unbindDeleteImageReferences(currentUser.getUser(), request);
            if (response == null || !Objects.equals(response.getData(), removeImageIds.size())) {
                throw new CustomException("图片删除条数与入参条数不一致");
            }
        }
        List<Long> imageIds = recordDTO.getImageIds();
        if (imageIds != null && !imageIds.isEmpty()) {
            List<RecordImagePO> recordImagePOS = new ArrayList<>(imageIds.size());
            for (Long imageId : imageIds) {
                recordImagePOS.add(RecordImagePO.builder()
                        .id(MyUtils.getPrimaryKey())
                        .coupleId(existing.getCoupleId())
                        .recordId(existing.getId())
                        .imageId(imageId)
                        .build());
            }
            int insertCnt = recordImageMapper.insertBatchRecordImage(recordImagePOS);
            if (insertCnt != imageIds.size()) {
                throw new CustomException("记录图片新增条数与入参条数不一致");
            }
            List<ImageReferenceItemDTO> references = new ArrayList<>(imageIds.size());
            for (int index = 0; index < imageIds.size(); index++) {
                references.add(new ImageReferenceItemDTO(imageIds.get(index), index == 0 ? "COVER" : "CONTENT"));
            }
            ImageReferenceBindDTO request = new ImageReferenceBindDTO();
            request.setBusinessType("RECORD");
            request.setBusinessId(existing.getId());
            request.setReferences(references);
            ApiResponse<Integer> response = feignClient.bindImageReferences(currentUser.getUser(), request);
            if (response == null || !Objects.equals(response.getData(), imageIds.size())) {
                throw new CustomException("图片新增条数与入参条数不一致");
            }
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

        if (dto.getImageIds() != null && !dto.getImageIds().isEmpty() && dto.getImageIds().stream().anyMatch(Objects::isNull)) {
            throw new ParamIllegalException("新增的图片中不能包含id为null的数据");
        }
        if (dto.getRemoveImageIds() != null && !dto.getRemoveImageIds().isEmpty() && dto.getRemoveImageIds().stream().anyMatch(Objects::isNull)) {
            throw new ParamIllegalException("需要删除的图片中不能包含id为null的数据");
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
