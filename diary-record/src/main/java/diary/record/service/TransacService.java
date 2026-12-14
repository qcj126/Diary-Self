package diary.record.service;

import diary.common.auth.CurrentUser;
import diary.record.entity.po.RecordImagePO;
import diary.record.entity.po.RecordPO;

import java.util.List;

public interface TransacService {
    void insert(
            RecordPO recordPO,
            List<RecordImagePO> recordImagePOS,
            CurrentUser currentUser
    );
}
