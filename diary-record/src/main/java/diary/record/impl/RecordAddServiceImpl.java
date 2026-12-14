package diary.record.impl;

import diary.common.auth.CurrentUser;
import diary.common.exception.ParamIllegalException;
import diary.record.entity.convert.DTOConvertToPO;
import diary.record.entity.dto.RecordDTO;
import diary.record.entity.po.RecordImagePO;
import diary.record.entity.po.RecordPO;
import diary.record.entity.vo.InsertStatusVO;
import diary.record.mapper.RecordMapper;
import diary.record.service.RecordAddService;
import diary.record.service.TransacService;
import diary.record.util.CanonicalFormUtil;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static diary.record.consts.RecordConst.ADDRESS_LENGTH;
import static diary.record.consts.RecordConst.CITYNAME_LENGTH;

/**
 * 共同记录新增业务实现。
 */
@Service
@RequiredArgsConstructor
public class RecordAddServiceImpl implements RecordAddService {
    private final TransacService transacService;
    private final RecordMapper recordMapper;
    private final CurrentUser currentUser;

    /*
    * 幂等请求内容指纹，若请求发生冲突，那么sha256会比较两份数据的hash来判断是否是相同数据的提交
    * */
    @Override
    public InsertStatusVO insertRecord(RecordDTO recordDTO) {
        validateParams(recordDTO);
        recordDTO.setId(MyUtils.getPrimaryKey());
        RecordPO recordPO = DTOConvertToPO.convertToPO(recordDTO);
        String currentSha256;
        try {
            Map<String, Object> footPrintForm = CanonicalFormUtil.canonicalRecordForm(recordDTO);
            String json = MyUtils.writeJson(footPrintForm, "格式化footPrintDTO为Map失败");
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(json.getBytes(StandardCharsets.UTF_8));
            currentSha256 = HexFormat.of().formatHex(digest);
            recordPO.setSha256(currentSha256);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

        List<RecordImagePO> recordImagePOS = new ArrayList<>();
        for (Long imageId : normalizeIds(recordDTO.getImageIds())) {
            recordImagePOS.add(RecordImagePO.builder()
                        .id(MyUtils.getPrimaryKey())
                        .coupleId(recordPO.getCoupleId())
                        .recordId(recordPO.getId())
                        .imageId(imageId)
                        .build());
        }
        // 在事务中插入数据。
        try {
            transacService.insert(recordPO, recordImagePOS, currentUser);
            return InsertStatusVO.builder()
                    .clientReqId(recordPO.getClientReqId())
                    .affectRecordRow(1)
                    .affectRecordImageRow(recordImagePOS.size())
                    .msg("记录全部插入成功")
                    .build();
        } catch (DuplicateKeyException dup) {
            // 查询record的sha256是否与请求相同
            RecordPO dbPO = recordMapper.selectRecord(recordPO.getClientReqId(), recordPO.getCoupleId());
            if (dbPO == null) {
                throw new RuntimeException("数据不存在，请稍后再试");
            }
            if (dbPO.getSha256().equals(currentSha256)) {
                return InsertStatusVO.builder()
                        .clientReqId(recordPO.getClientReqId())
                        .affectRecordRow(0)
                        .affectRecordImageRow(0)
                        .msg("记录已存在且内容一致，幂等返回")
                        .build();
            } else {
                throw new RuntimeException("插入失败，请稍后重试");
            }
        } catch (RuntimeException e) {
            // 封装InsertStatusVO并返回
            return InsertStatusVO.builder()
                    .clientReqId(recordPO.getClientReqId())
                    .affectRecordRow(0)
                    .affectRecordImageRow(0)
                    .msg(e.getMessage())
                    .build();
        }
    }

    private void validateParams(RecordDTO dto) {
        if (dto.getCoupleId() == null) {
            throw new ParamIllegalException("情侣关系ID不能为空");
        }
        if (dto.getCoupleId() <= 0) {
            throw new ParamIllegalException("情侣关系ID必须大于0");
        }
        if (dto.getClientReqId() == null || dto.getClientReqId().isBlank()) {
            throw new ParamIllegalException("幂等请求ID不能为空");
        }
        validateRequiredText(dto.getAddress(), "详细地址", ADDRESS_LENGTH);
        validateRequiredText(dto.getCityName(), "城市名称", CITYNAME_LENGTH);

        if (dto.getEventTime() == null) {
            throw new ParamIllegalException("记录发生时间不能为空");
        }

        if (dto.getDescription() == null) {
            throw new ParamIllegalException("记录事件描述不能为空");
        }

        if (dto.getMoodIndex() == null) {
            throw new ParamIllegalException("心情星级不能为空");
        }
    }

    private Set<Long> normalizeIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }
        return ids.stream()
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private void validateRequiredText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ParamIllegalException(fieldName + "不能为空");
        }
        if (value.trim().length() > maxLength) {
            throw new ParamIllegalException(fieldName + "不能超过" + maxLength + "个字符");
        }
    }
}
