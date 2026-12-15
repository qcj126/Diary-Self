package diary.footprint.impl;

import diary.common.exception.ParamIllegalException;
import diary.common.entity.file.dto.ImageReferenceBindDTO;
import diary.common.entity.file.dto.ImageReferenceItemDTO;
import diary.common.result.ApiResponse;
import diary.footprint.entity.convert.DTOConvertToPO;
import diary.footprint.entity.dto.FootPrintDTO;
import diary.footprint.entity.po.FootPrintPO;
import diary.footprint.entity.vo.InsertStatusVO;
import diary.footprint.mapper.FootPrintMapper;
import diary.footprint.feignclient.FileFeignClient;
import diary.footprint.service.FootPrintAddService;
import diary.footprint.util.CanonicalFormUtil;
import diary.utils.common.MyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Map;
import java.util.List;
import java.util.Objects;

import static diary.footprint.consts.fpConst.ADDRESS_LENGTH;
import static diary.footprint.consts.fpConst.CITYNAME_LENGTH;
import static diary.footprint.consts.fpConst.MAX_LATITUDE;
import static diary.footprint.consts.fpConst.MAX_LONGITUDE;
import static diary.footprint.consts.fpConst.MIN_LATITUDE;
import static diary.footprint.consts.fpConst.MIN_LONGITUDE;
import static diary.footprint.consts.fpConst.PROVINCE_LENGTH;
import static diary.footprint.consts.fpConst.SITENAME_LENGTH;
import static diary.footprint.consts.fpConst.ZERO;

@Service
@Slf4j
@RequiredArgsConstructor
public class FootPrintAddServiceImpl implements FootPrintAddService {
    private final FootPrintMapper footPrintMapper;
    private final FileFeignClient fileFeignClient;

    @Override
    @GlobalTransactional(name = "footprint-add-global-transaction", rollbackFor = Exception.class, timeoutMills = 30_000)
    @Transactional(rollbackFor = Exception.class)
    public InsertStatusVO addFootPrint(FootPrintDTO footPrintDTO, Long userId) {
        validateParams(footPrintDTO);
        if (userId == null || userId <= ZERO) {
            throw new ParamIllegalException("当前用户ID无效");
        }
        // 先执行插入操作
        long primaryKey = MyUtils.getPrimaryKey();
        footPrintDTO.setId(primaryKey);
        FootPrintPO po = DTOConvertToPO.convertToPO(footPrintDTO);
        // 比对记录中的sha256和此次请求的业务数据的sha256
        String currentSha256;
        try {
            long start = System.currentTimeMillis();
            bindCover(footPrintDTO.getImageId(), primaryKey, userId);
            Map<String, Object> footPrintForm = CanonicalFormUtil.canonicalFootPrintForm(footPrintDTO);
            String json = MyUtils.writeJson(footPrintForm, "格式化footPrintDTO为Map失败");
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(json.getBytes(StandardCharsets.UTF_8));
            currentSha256 = HexFormat.of().formatHex(digest);
            log.info("新增足迹功能生成业务sha256耗时：{} ms", System.currentTimeMillis() - start);
            po.setSha256(currentSha256);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        int cnt = 0;
        try {
            long start1 = System.currentTimeMillis();
            cnt = footPrintMapper.insertFootPrint(po);
            if (cnt != 1) {
                throw new IllegalStateException("足迹记录写入失败");
            }
            log.info("足迹功能新增耗时：{} ms", System.currentTimeMillis() - start1);
            long start2 = System.currentTimeMillis();
            bindCover(footPrintDTO.getImageId(), primaryKey, userId);
            log.info("新增足迹功能调用文件服务绑定正常图与缩略图耗时：{} ms", System.currentTimeMillis() - start2);
        } catch (DuplicateKeyException e) {
            log.info("已有实例插入数据，唯一键冲突");
            try {
                // 查看数据库中冲突数据
                FootPrintPO dbPO = footPrintMapper.selectFootPrint(po.getClientReqId(), po.getCoupleId());
                if (dbPO == null) {
                    throw new RuntimeException("数据异常，请稍后重试");
                }
                if (!dbPO.getSha256().equals(currentSha256)) {
                    return InsertStatusVO.builder()
                            .affectRow(cnt)
                            .msg("数据冲突，请刷新界面后再试")
                            .clientReqId(footPrintDTO.getClientReqId())
                            .build();
                }
            } catch (RuntimeException ex) {
                throw new RuntimeException(Arrays.toString(ex.getSuppressed()));
            }
        }
        return InsertStatusVO.builder()
                .affectRow(cnt)
                .msg("数据插入成功")
                .clientReqId(footPrintDTO.getClientReqId())
                .build();
    }

    private void bindCover(Long imageId, Long footprintId, Long userId) {
        ImageReferenceBindDTO request = new ImageReferenceBindDTO();
        request.setBusinessType("FOOTPRINT");
        request.setBusinessId(footprintId);
        request.setReferences(List.of(new ImageReferenceItemDTO(imageId, "COVER")));
        ApiResponse<Integer> response = fileFeignClient.bindImageReferences(userId, request);
        if (response == null || !Objects.equals(response.getData(), 1)) {
            throw new IllegalStateException("足迹封面绑定失败");
        }
    }

    private void validateParams(FootPrintDTO dto) {
        if (dto == null) {
            throw new ParamIllegalException("足迹参数不能为空");
        }
        if (dto.getCoupleId() == null) {
            throw new ParamIllegalException("情侣关系ID不能为空");
        }
        if (dto.getCoupleId() <= ZERO) {
            throw new ParamIllegalException("情侣关系ID必须大于" + ZERO);
        }
        if (dto.getClientReqId().isBlank()) {
            throw new ParamIllegalException("幂等请求ID不能为空");
        }

        validateRequiredText(dto.getSiteName(), "地点名称", SITENAME_LENGTH);
        validateRequiredText(dto.getAddress(), "详细地址", ADDRESS_LENGTH);
        validateRequiredText(dto.getProvinceName(), "省份名称", PROVINCE_LENGTH);
        validateRequiredText(dto.getCityName(), "城市名称", CITYNAME_LENGTH);

        if (dto.getVisitTime() == null) {
            throw new ParamIllegalException("到访时间不能为空");
        }

        BigDecimal longitude = dto.getLongitude();
        BigDecimal latitude = dto.getLatitude();
        if ((longitude == null) != (latitude == null)) {
            throw new ParamIllegalException("经度和纬度必须同时填写或同时为空");
        }
        if (longitude != null && (longitude.compareTo(MIN_LONGITUDE) < ZERO || longitude.compareTo(MAX_LONGITUDE) > ZERO)) {
            throw new ParamIllegalException("经度必须在" + MIN_LONGITUDE + "到" + MAX_LONGITUDE + "之间");
        }
        if (latitude != null && (latitude.compareTo(MIN_LATITUDE) < ZERO || latitude.compareTo(MAX_LATITUDE) > ZERO)) {
            throw new ParamIllegalException("纬度必须在"+ MIN_LATITUDE + "到"+ MAX_LATITUDE +"之间");
        }

        if (dto.getImageId() == null || dto.getImageId() <= ZERO) {
            throw new ParamIllegalException("足迹封面图片ID必须大于" + ZERO);
        }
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
