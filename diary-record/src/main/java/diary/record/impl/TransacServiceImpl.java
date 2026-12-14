package diary.record.impl;

import diary.common.auth.CurrentUser;
import diary.common.exception.CustomException;
import diary.common.result.ApiResponse;
import diary.common.entity.file.dto.ImageReferenceBindDTO;
import diary.common.entity.file.dto.ImageReferenceItemDTO;
import diary.record.entity.po.RecordImagePO;
import diary.record.entity.po.RecordPO;
import diary.record.feignclient.FileFeignClient;
import diary.record.mapper.RecordImageMapper;
import diary.record.mapper.RecordMapper;
import diary.record.service.TransacService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransacServiceImpl implements TransacService {
    private final RecordMapper recordMapper;
    private final RecordImageMapper recordImageMapper;
    private final FileFeignClient fileFeignClient;

    @Override
    @GlobalTransactional(name = "record-add-global-transaction", rollbackFor = Exception.class, timeoutMills = 30_000)
    @Transactional(rollbackFor = Exception.class)
    // 此处使用seata进行处理，file、record、recordImage，file添加字段bound和business
    public void insert(
            RecordPO recordPO,
            List<RecordImagePO> recordImagePOS,
            CurrentUser currentUser
    ) {
        int recordImageCnt = 0;
        int recordCnt = recordMapper.insertRecord(recordPO);
        if (!recordImagePOS.isEmpty()) {
            recordImageCnt = recordImageMapper.insertBatchRecordImage(recordImagePOS);
        }

        if (recordCnt != 1
                || recordImageCnt != recordImagePOS.size()) {
            throw new RuntimeException("数据插入失败，请稍后重试");
        }

        if (!recordImagePOS.isEmpty()) {
            List<ImageReferenceItemDTO> references = new ArrayList<>(recordImagePOS.size());
            for (int index = 0; index < recordImagePOS.size(); index++) {
                references.add(new ImageReferenceItemDTO(
                        recordImagePOS.get(index).getImageId(), index == 0 ? "COVER" : "CONTENT"
                ));
            }
            ImageReferenceBindDTO request = new ImageReferenceBindDTO();
            request.setBusinessType("RECORD");
            request.setBusinessId(recordPO.getId());
            request.setReferences(references);
            ApiResponse<Integer> result = fileFeignClient.bindImageReferences(currentUser.getUser(), request);
            validateRemoteUpdate(result, recordImagePOS.size(), "图片");
        }
    }

    private void validateRemoteUpdate(ApiResponse<Integer> result, int expectedCount, String resourceName) {
        if (result == null || !Objects.equals(result.getData(), expectedCount)) {
            throw new CustomException(resourceName + "修改条数与入参条数不一致");
        }
    }
}
