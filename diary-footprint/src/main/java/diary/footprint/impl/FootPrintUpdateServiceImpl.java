package diary.footprint.impl;

import diary.common.exception.ConflictException;
import diary.common.exception.NullResultException;
import diary.common.exception.ParamIllegalException;
import diary.footprint.entity.convert.DTOConvertToPO;
import diary.footprint.entity.dto.FootPrintDTO;
import diary.footprint.entity.po.FootPrintPO;
import diary.footprint.mapper.FootPrintMapper;
import diary.footprint.service.FootPrintUpdateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import static diary.footprint.consts.fpConst.ADDRESS_LENGTH;
import static diary.footprint.consts.fpConst.CITYNAME_LENGTH;
import static diary.footprint.consts.fpConst.MAX_LATITUDE;
import static diary.footprint.consts.fpConst.MAX_LONGITUDE;
import static diary.footprint.consts.fpConst.MIN_LATITUDE;
import static diary.footprint.consts.fpConst.MIN_LONGITUDE;
import static diary.footprint.consts.fpConst.PROVINCE_LENGTH;
import static diary.footprint.consts.fpConst.SITENAME_LENGTH;

@Service
@Slf4j
@RequiredArgsConstructor
public class FootPrintUpdateServiceImpl implements FootPrintUpdateService {
    private final FootPrintMapper footPrintMapper;

    @Override
    public String updateFootPrint(FootPrintDTO footPrintDTO) {
        // 需要查询最新状态后，再进行修改。
        validateParams(footPrintDTO);
        FootPrintPO toPO = DTOConvertToPO.convertToPO(footPrintDTO);
        FootPrintPO po = footPrintMapper.selectFootPrintByIdAndCoupleId(toPO);
        if (po == null) {
            throw new NullResultException("足迹不存在或不属于指定情侣关系");
        }
        int cnt = footPrintMapper.updateFootPrint(toPO);
        if (cnt != 1) {
            throw new ConflictException("足迹已被其他操作修改，请刷新后重试");
        }
        return "数据更新成功";
    }

    private void validateParams(FootPrintDTO dto) {
        if (dto == null) {
            throw new ParamIllegalException("足迹参数不能为空");
        }
        if (dto.getCoupleId() == null) {
            throw new ParamIllegalException("情侣关系ID不能为空");
        }
        if (dto.getCoupleId() <= 0) {
            throw new ParamIllegalException("情侣关系ID必须大于0");
        }
        if (dto.getId() == null || dto.getId() <= 0) {
            throw new ParamIllegalException("足迹ID必须大于0");
        }
        if (dto.getVersionId() == null || dto.getVersionId() < 0) {
            throw new ParamIllegalException("版本号不能为空且不能小于0");
        }

        if (dto.getSiteName() != null && !dto.getSiteName().isBlank()
                && dto.getSiteName().trim().length() > SITENAME_LENGTH) {
            throw new ParamIllegalException("地点名称不能超过" + SITENAME_LENGTH + "个字符");
        }
        if (dto.getAddress() != null && !dto.getAddress().isBlank()
                && dto.getAddress().trim().length() > ADDRESS_LENGTH) {
            throw new ParamIllegalException("详细地址不能超过" + ADDRESS_LENGTH + "个字符");
        }
        if (dto.getProvinceName() != null && !dto.getProvinceName().isBlank()
                && dto.getProvinceName().trim().length() > PROVINCE_LENGTH) {
            throw new ParamIllegalException("省份名称不能超过" + PROVINCE_LENGTH + "个字符");
        }
        if (dto.getCityName() != null && !dto.getCityName().isBlank()
                && dto.getCityName().trim().length() > CITYNAME_LENGTH) {
            throw new ParamIllegalException("城市名称不能超过" + CITYNAME_LENGTH + "个字符");
        }

        BigDecimal longitude = dto.getLongitude();
        BigDecimal latitude = dto.getLatitude();
        if ((longitude == null) != (latitude == null)) {
            throw new ParamIllegalException("经度和纬度必须同时填写或同时为空");
        }
        if (longitude != null && (longitude.compareTo(MIN_LONGITUDE) < 0 || longitude.compareTo(MAX_LONGITUDE) > 0)) {
            throw new ParamIllegalException("经度必须在-180到180之间");
        }
        if (latitude != null && (latitude.compareTo(MIN_LATITUDE) < 0 || latitude.compareTo(MAX_LATITUDE) > 0)) {
            throw new ParamIllegalException("纬度必须在-90到90之间");
        }

        if (dto.getImageId() != null && dto.getImageId() <= 0) {
            throw new ParamIllegalException("图片ID必须大于0");
        }
    }
}
