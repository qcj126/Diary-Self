package diary.record.controller;

import diary.common.result.ApiResponse;
import diary.record.entity.dto.RecordDTO;
import diary.record.entity.vo.InsertStatusVO;
import diary.record.entity.vo.RecordVO;
import diary.record.service.RecordAddService;
import diary.record.service.RecordDeleteService;
import diary.record.service.RecordQueryService;
import diary.record.service.RecordUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

    // 删除一条共同记录及其本地图片关系；不删除原图和缩略图
    @DeleteMapping("/delete")
    public ApiResponse<String> deleteRecord(@RequestBody RecordDTO recordDTO) {
        return ApiResponse.success(deleteService.deleteRecord(recordDTO));
    }

    // 修改一条共同记录的基础字段；图片与缩略图不在此接口处理
    @PostMapping("/update")
    public ApiResponse<String> updateRecord(@RequestBody RecordDTO recordDTO) {
        return ApiResponse.success(updateService.updateRecord(recordDTO));
    }

    @GetMapping("/query/{id}")
    public ApiResponse<RecordVO> queryRecordDetail(
            @PathVariable Long id,
            @RequestParam Long coupleId) {
        return ApiResponse.success(queryService.queryRecordDetail(id, coupleId));
    }

    @GetMapping("/query")
    public ApiResponse<List<RecordVO>> queryRecords(
            @RequestParam(required = false) Integer pageIndex,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam Long coupleId) {
        return ApiResponse.success(queryService.queryRecords(pageIndex, pageSize, coupleId));
    }

    // 使用seata的AT模式新增记录（包括记录、足迹、文件、账单）

}
