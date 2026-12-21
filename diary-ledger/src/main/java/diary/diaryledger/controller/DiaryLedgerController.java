package diary.diaryledger.controller;

import diary.common.entity.ledger.LedgerBill;
import diary.common.entity.ledger.LedgerPageVO;
import diary.common.entity.ledger.LedgerQuery;
import diary.common.entity.ledger.LedgerStatisticsVO;
import diary.common.entity.ledger.LedgerTag;
import diary.common.result.ApiResponse;
import diary.config.logconfig.OperLog;
import diary.diaryledger.service.DiaryLedgerAddService;
import diary.diaryledger.service.DiaryLedgerDeleteService;
import diary.diaryledger.service.DiaryLedgerQueryService;
import diary.diaryledger.service.DiaryLedgerUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.List;
import java.util.Collections;

@RestController
@RequestMapping("/ledger")
@RequiredArgsConstructor
public class DiaryLedgerController {
    private final DiaryLedgerAddService addService;
    private final DiaryLedgerUpdateService updateService;
    private final DiaryLedgerDeleteService deleteService;
    private final DiaryLedgerQueryService queryService;

    @OperLog(module = "共同记账", description = "新增账单", operationType = "INSERT", saveResult = true)
    @PostMapping("/insert")
    public ApiResponse<Long> insert(@RequestBody LedgerBill bill) {
        return ApiResponse.success(addService.addBills(Collections.singletonList(bill)).getFirst());
    }

    @OperLog(module = "共同记账", description = "批量新增账单", operationType = "INSERT", saveResult = true)
    @PostMapping("/insert/batch")
    public ApiResponse<List<Long>> insertBatch(@RequestBody List<LedgerBill> bills) {
        return ApiResponse.success(addService.addBills(bills));
    }

    @OperLog(module = "共同记账", description = "修改账单", operationType = "UPDATE", saveResult = true)
    @PostMapping("/update")
    public ApiResponse<Integer> update(@RequestBody LedgerBill bill) {
        return ApiResponse.success(updateService.updateBills(Collections.singletonList(bill)));
    }

    @OperLog(module = "共同记账", description = "批量修改账单", operationType = "UPDATE", saveResult = true)
    @PostMapping("/update/batch")
    public ApiResponse<Integer> updateBatch(@RequestBody List<LedgerBill> bills) {
        return ApiResponse.success(updateService.updateBills(bills));
    }

    @OperLog(module = "共同记账", description = "删除账单", operationType = "DELETE", saveResult = true)
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Integer> delete(@PathVariable Long id) {
        return ApiResponse.success(deleteService.deleteBills(Collections.singletonList(id)));
    }

    @OperLog(module = "共同记账", description = "批量删除账单", operationType = "DELETE", saveResult = true)
    @DeleteMapping("/delete/batch")
    public ApiResponse<Integer> deleteBatch(@RequestBody List<Long> ids) {
        return ApiResponse.success(deleteService.deleteBills(ids));
    }

    @OperLog(module = "共同记账", description = "查询账单详情", operationType = "SELECT", saveResult = true)
    @GetMapping("/query/{id}")
    public ApiResponse<LedgerBill> detail(@PathVariable Long id) {
        return ApiResponse.success(queryService.detail(id));
    }

    @OperLog(module = "共同记账", description = "分页查询账单", operationType = "SELECT", saveResult = true)
    @GetMapping("/query")
    public ApiResponse<LedgerPageVO> page(@ModelAttribute LedgerQuery query) {
        return ApiResponse.success(queryService.page(query));
    }

    @OperLog(module = "共同记账", description = "查询记账统计", operationType = "SELECT", saveResult = true)
    @GetMapping("/statistics")
    public ApiResponse<LedgerStatisticsVO> statistics(@RequestParam(defaultValue = "month") String period,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(queryService.statistics(period, date));
    }

    @OperLog(module = "共同记账", description = "查询记账分类", operationType = "SELECT", saveResult = true)
    @GetMapping("/tags")
    public ApiResponse<List<LedgerTag>> tags() {
        return ApiResponse.success(queryService.tags());
    }

    @OperLog(module = "共同记账", description = "新增记账分类", operationType = "INSERT", saveResult = true)
    @PostMapping("/tags")
    public ApiResponse<LedgerTag> addTag(@RequestBody LedgerTag tag) {
        return ApiResponse.success(addService.addTag(tag));
    }

    @OperLog(module = "共同记账", description = "删除记账分类", operationType = "DELETE", saveResult = true)
    @DeleteMapping("/tags/{id}")
    public ApiResponse<Integer> deleteTag(@PathVariable String id) {
        return ApiResponse.success(deleteService.deleteTag(id));
    }
}
