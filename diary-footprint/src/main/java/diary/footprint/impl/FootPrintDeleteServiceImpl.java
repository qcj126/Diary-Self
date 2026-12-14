package diary.footprint.impl;

import diary.common.exception.ParamIllegalException;
import diary.footprint.entity.po.FootPrintPO;
import diary.footprint.entity.vo.DeleteStatusVO;
import diary.footprint.mapper.FootPrintMapper;
import diary.footprint.service.FootPrintDeleteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class FootPrintDeleteServiceImpl implements FootPrintDeleteService {
    private final FootPrintMapper footPrintMapper;

    @Override
    public DeleteStatusVO deleteFootPrint(List<Map<String, String>> req) {
        validateParams(req);

        // 先查询数据库中数据条数
        List<Long> ids = req.stream().map(map -> Long.valueOf(map.get("id"))).sorted().collect(Collectors.toList());

        List<FootPrintPO> footPrintPOS = footPrintMapper.selectFootPrintByIds(ids);
        if (footPrintPOS.isEmpty()) {
            throw new ParamIllegalException("数据库中数据为空");
        }
        DeleteStatusVO deleteStatusVO = new DeleteStatusVO();
        if (footPrintPOS.size() != ids.size()) {
            List<String> failSiteNameList = new ArrayList<>();
            for (int i = footPrintPOS.size() - 1; i < ids.size(); i++) {
                failSiteNameList.add(footPrintPOS.get(i).getSiteName());
            }
            deleteStatusVO.setFailSiteNameList(failSiteNameList);
            deleteStatusVO.setMsg("部分数据删除成功");
        }
        List<String> successSiteNameList = new ArrayList<>();
        for (FootPrintPO footPrintPO : footPrintPOS) {
            successSiteNameList.add(footPrintPO.getSiteName());
        }
        deleteStatusVO.setSuccessSiteNameList(successSiteNameList);
        deleteStatusVO.setMsg("全部数据删除成功");

        return deleteStatusVO;
    }

    private void validateParams(List<Map<String, String>> req) {
        if (req.isEmpty()) {
            throw new ParamIllegalException("请求列表不能为空");
        }
        for (Map<String, String> map : req) {
            Set<String> keys = map.keySet();
            for (String key : keys) {
                if (key == null || (!key.equals("id") && !key.equals("coupleId") && !key.equals("siteName"))) {
                    throw new ParamIllegalException("请求列表中存在非法数据键");
                }
                if (map.get(key) == null) {
                    throw new ParamIllegalException("请求列表中存在空数据");
                }
            }
        }
    }
}
