package diary.record.controller;

import diary.common.result.ApiResponse;
import diary.record.entity.dto.RecordDTO;
import diary.record.entity.vo.InsertStatusVO;
import diary.record.service.RecordAddService;
import diary.record.service.RecordDeleteService;
import diary.record.service.RecordQueryService;
import diary.record.service.RecordUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/record")
@RequiredArgsConstructor
public class RecordController {
    private final RecordAddService addService;
    private final RecordDeleteService deleteService;
    private final RecordUpdateService updateService;
    private final RecordQueryService queryService;

    // 增加一条共同记录
    // 此次涉及到缩略图、图片上传、记录图片关系表
    // 入参：情侣id、有序图片ID列表（第一张为封面）、幂等请求id、地点、城市、此次事件的描述、心情指数、事件发生日期
    @PostMapping("/insert")
    public ApiResponse<InsertStatusVO> insertRecord(@RequestBody RecordDTO recordDTO) {
        return ApiResponse.success(addService.insertRecord(recordDTO));
    }

    // 删除一条共同记录

    // 修改一条共同记录的基础字段；图片与缩略图不在此接口处理
    @PostMapping("/update")
    public ApiResponse<String> updateRecord(@RequestBody RecordDTO recordDTO) {
        return ApiResponse.success(updateService.updateRecord(recordDTO));
    }

    // 查询一条共同记录

    // 使用seata的AT模式新增记录（包括记录、足迹、文件、账单）

}
