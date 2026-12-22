package diary.diaryledger.service;

import diary.common.exception.ParamIllegalException;
import diary.utils.common.MyUtils;
import org.springframework.stereotype.Service;

/** 校验各记账接口传入的情侣ID，不查询远程情侣关系。 */
@Service
public class LedgerScopeService {
    public Long coupleId(Long coupleId) {
        MyUtils.check().notNull(coupleId, "情侣ID");
        if (coupleId <= 0) {
            throw new ParamIllegalException("情侣ID必须大于0");
        }
        return coupleId;
    }
}
