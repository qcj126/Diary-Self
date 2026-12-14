package diary.footprint.controller;

import diary.common.result.ApiResponse;
import diary.common.auth.CurrentUser;
import diary.footprint.entity.dto.FootPrintDTO;
import diary.footprint.entity.vo.DeleteStatusVO;
import diary.footprint.entity.vo.FootPrintVO;
import diary.footprint.entity.vo.InsertStatusVO;
import diary.footprint.service.FootPrintAddService;
import diary.footprint.service.FootPrintDeleteService;
import diary.footprint.service.FootPrintQueryService;
import diary.footprint.service.FootPrintUpdateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/footprint")
@RequiredArgsConstructor
public class FootPrintController {
    private final FootPrintAddService addService;
    private final FootPrintDeleteService deleteService;
    private final FootPrintUpdateService updateService;
    private final FootPrintQueryService queryService;
    private final CurrentUser currentUser;

    // 新增足迹记录
    @PostMapping("/insert")
    public ApiResponse<InsertStatusVO> addFootPrint(@RequestBody FootPrintDTO footPrintDTO) {
        return ApiResponse.success(addService.addFootPrint(footPrintDTO, currentUser.getUser()));
    }

    // 删除足迹记录
    @DeleteMapping("/delete")
    public ApiResponse<DeleteStatusVO> deleteFootPrint(@RequestBody List<Map<String, String>> req) {
        return ApiResponse.success(deleteService.deleteFootPrint(req));
    }

    // 修改足迹记录
    @PostMapping("/update")
    public ApiResponse<String> updateFootPrint(@RequestBody FootPrintDTO footPrintDTO) {
        return ApiResponse.success(updateService.updateFootPrint(footPrintDTO));
    }

    // 查询足迹记录
    @GetMapping("/qry")
    public ApiResponse<List<FootPrintVO>> queryFootPrint(
            @RequestParam Integer pageIndex,
            @RequestParam Integer pageSize,
            @RequestParam Long coupleId) {
        return ApiResponse.success(queryService.queryFootPrint(pageIndex, pageSize, coupleId));
    }

}
