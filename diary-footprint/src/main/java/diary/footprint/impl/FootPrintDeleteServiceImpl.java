package diary.footprint.impl;

import diary.common.exception.ConflictException;
import diary.common.exception.NullResultException;
import diary.common.exception.ParamIllegalException;
import diary.footprint.entity.dto.FootPrintDTO;
import diary.footprint.entity.po.FootPrintPO;
import diary.footprint.entity.vo.DeleteStatusVO;
import diary.footprint.mapper.FootPrintMapper;
import diary.footprint.service.FootPrintDeleteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FootPrintDeleteServiceImpl implements FootPrintDeleteService {
    private final FootPrintMapper footPrintMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteStatusVO deleteFootPrint(List<FootPrintDTO> requests) {
        Long coupleId = validateRequests(requests);
        List<Long> ids = requests.stream().map(FootPrintDTO::getId).sorted().toList();
        List<FootPrintPO> existing = footPrintMapper.selectFootPrintByIds(ids, coupleId);
        if (existing.size() != ids.size()) {
            throw new NullResultException("部分足迹不存在或不属于指定情侣关系");
        }

        int deleted = footPrintMapper.deleteFootPrintByIdsAndVersions(requests, coupleId);
        if (deleted != requests.size()) {
            throw new ConflictException("部分足迹已被其他操作修改，请刷新后重试");
        }

        return DeleteStatusVO.builder()
                .successSiteNameList(existing.stream().map(FootPrintPO::getSiteName).toList())
                .failSiteNameList(List.of())
                .msg("全部数据删除成功")
                .build();
    }

    private Long validateRequests(List<FootPrintDTO> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new ParamIllegalException("删除请求列表不能为空");
        }
        Long coupleId = null;
        Set<Long> ids = new HashSet<>();
        for (FootPrintDTO request : requests) {
            if (request == null || request.getId() == null || request.getId() <= 0) {
                throw new ParamIllegalException("足迹ID必须大于0");
            }
            if (request.getCoupleId() == null || request.getCoupleId() <= 0) {
                throw new ParamIllegalException("情侣关系ID必须大于0");
            }
            if (request.getVersionId() == null || request.getVersionId() < 0) {
                throw new ParamIllegalException("版本号不能为空且不能小于0");
            }
            if (!ids.add(request.getId())) {
                throw new ParamIllegalException("删除请求中存在重复足迹ID");
            }
            if (coupleId == null) {
                coupleId = request.getCoupleId();
            } else if (!coupleId.equals(request.getCoupleId())) {
                throw new ParamIllegalException("一次批量删除只能处理同一个情侣关系的数据");
            }
        }
        return coupleId;
    }
}
