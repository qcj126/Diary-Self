package diary.footprint.impl;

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
import java.time.LocalDateTime;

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
        String clientReqId = footPrintDTO.getClientReqId();
        Long coupleId = footPrintDTO.getCoupleId();
        FootPrintPO toPO = DTOConvertToPO.convertToPO(footPrintDTO);
        // 最多重试一次，如果更新依旧失败，则告诉用户刷新页面后重试
        for (int i = 0; i < 2; i++) {
            FootPrintPO po = footPrintMapper.selectFootPrint(clientReqId, coupleId);
            if (po == null) {
                throw new NullResultException("查询到的足迹数据为空" + "，请求id：" + clientReqId + ", 情侣id：" + coupleId);
            }
            LocalDateTime updateTime = po.getUpdateTime();
            if (updateTime == null) {
                throw new NullResultException("查询到的更新时间为空" + "，请求id：" + clientReqId + ", 情侣id：" + coupleId);
            }
            // 更新时带上更新时间，如果更新行数为0，则证明对象已更新过此条消息，则需要重新查询数据
            int cnt = footPrintMapper.updateFootPrint(clientReqId, coupleId, updateTime, toPO);
            if (cnt == 1) {
                return "数据更新成功";
            }
        }
        return "数据更新失败，请刷新页面后重试";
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
        if (dto.getClientReqId().isBlank()) {
            throw new ParamIllegalException("幂等请求ID不能为空");
        }

        if (!dto.getSiteName().isBlank() && dto.getSiteName().trim().length() > SITENAME_LENGTH) {
            throw new ParamIllegalException("地点名称不能超过" + SITENAME_LENGTH + "个字符");
        }
        if (!dto.getAddress().isBlank() && dto.getAddress().trim().length() > ADDRESS_LENGTH) {
            throw new ParamIllegalException("详细地址不能超过" + ADDRESS_LENGTH + "个字符");
        }
        if (!dto.getProvinceName().isBlank() && dto.getProvinceName().trim().length() > PROVINCE_LENGTH) {
            throw new ParamIllegalException("省份名称不能超过" + PROVINCE_LENGTH + "个字符");
        }
        if (!dto.getCityName().isBlank() && dto.getCityName().trim().length() > CITYNAME_LENGTH) {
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
