package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.ExpertExtractExportDto;
import com.shy.db.bo.ExpertExtractBo;
import com.shy.db.entity.XhyExpertExtract;
import com.shy.db.service.ExpertExtractService;
import com.shy.db.service.ExportTaskService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/1/25
 * @desc
 */
@RestController
@RequestMapping("/admin/expertExtract")
@Tag(name= "专家抽签api")
public class AdminExpertExtractController {

    @Autowired
    private ExpertExtractService expertExtractService;
    @Autowired
    private ExportTaskService exportTaskService;

    @Operation(summary = "抽签列表")
    @GetMapping("list")
    public Object list(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(expertExtractService.list(shId, page, size));
    }

    @Operation(summary = "抽签详情")
    @GetMapping("resultList")
    public Object resultList(@RequestShId Integer shId, Integer status, @RequestParam Integer extractId,
                       @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                       String keyword) {
        return ResponseUtil.ok(expertExtractService.resultList(shId, status, extractId, page, size, keyword));
    }

    @Operation(summary = "保存并抽签")
    @PostMapping("save")
    public Object saveAndExtract(@RequestBody XhyExpertExtract expertExtract, @RequestShId Integer shId) {
        // 请求体不是表单绑定链路，租户由控制器从令牌覆盖
        expertExtract.setShId(shId);
        expertExtractService.saveExpertExtract(expertExtract, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "删除抽签事项（软删除，仅从列表隐藏，不删抽签结果）")
    @PostMapping("delete")
    public Object delete(@RequestShId Integer shId, @RequestParam Integer extractId) {
        expertExtractService.deleteExpertExtract(shId, extractId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "保存并抽签")
    @PostMapping("saveAndExtract")
    public Object saveAndExtract(@RequestBody ExpertExtractBo expertExtract, @RequestUser Long userId, @RequestShId Integer shId) {
        expertExtract.setShId(shId);
        expertExtractService.saveAndExtract(expertExtract, userId, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "通知专家处理抽签")
    @PostMapping("pushMessage")
    public Object pushMessage(@RequestParam Integer extractId, @RequestShId Integer shId) {
        expertExtractService.pushMessage(extractId, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "修改状态")
    @PostMapping("updateStatus")
    public Object updateStatus(@RequestParam Long id, @RequestParam Integer status, @RequestShId Integer shId) {
        expertExtractService.updateStatusById(id, status, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "创建编号抽签并入池")
    @PostMapping("createPool")
    public Object createPool(@RequestBody ExpertExtractBo expertExtract, @RequestUser Long userId, @RequestShId Integer shId) {
        expertExtract.setShId(shId);
        expertExtractService.createPoolExtract(expertExtract, userId, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "标记/取消回避")
    @PostMapping("markAvoided")
    public Object markAvoided(@RequestParam Long resultId, @RequestParam boolean avoided, String avoidReason, @RequestShId Integer shId) {
        expertExtractService.markAvoided(resultId, avoided, avoidReason, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "批量标记回避")
    @PostMapping("batchMarkAvoided")
    public Object batchMarkAvoided(@RequestParam String resultIds, String avoidReason, @RequestShId Integer shId) {
        if (resultIds == null || resultIds.trim().isEmpty()) {
            return ResponseUtil.badArgument();
        }
        List<Long> ids = Arrays.stream(resultIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return ResponseUtil.badArgument();
        }
        expertExtractService.batchMarkAvoided(ids, avoidReason != null ? avoidReason : "", shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "生成抽签编号")
    @PostMapping("generateDrawCodes")
    public Object generateDrawCodes(@RequestShId Integer shId, @RequestParam Integer extractId) {
        expertExtractService.generateDrawCodes(shId, extractId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "随机抽取一个编号")
    @GetMapping("drawOneNumber")
    public Object drawOneNumber(@RequestShId Integer shId, @RequestParam Integer extractId, @RequestParam(required = false) Integer tagId) {
        return ResponseUtil.ok(expertExtractService.drawOneNumber(shId, extractId, tagId));
    }

    @Operation(summary = "保存编号抽取结果")
    @PostMapping("saveDrawResult")
    public Object saveDrawResult(@RequestParam Long resultId, @RequestParam Integer formalType, @RequestParam String drawParty, @RequestShId Integer shId) {
        expertExtractService.saveDrawResult(resultId, formalType, drawParty, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "取消编号抽取")
    @PostMapping("removeDrawResult")
    public Object removeDrawResult(@RequestParam Long resultId, @RequestShId Integer shId) {
        expertExtractService.removeDrawResult(resultId, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "一键清空抽签结果")
    @PostMapping("clearAllDrawResults")
    public Object clearAllDrawResults(@RequestShId Integer shId, @RequestParam Integer extractId) {
        expertExtractService.clearAllDrawResults(shId, extractId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "获取编号抽中列表")
    @GetMapping("drawResults")
    public Object drawResults(@RequestShId Integer shId, @RequestParam Integer extractId) {
        return ResponseUtil.ok(expertExtractService.getDrawResults(shId, extractId));
    }

    @Operation(summary = "导出抽签结果（异步任务）")
    @PostMapping("exportResult")
    public Object exportResult(@RequestBody ExpertExtractExportDto dto, @RequestShId Integer shId, HttpServletRequest request) {
        // 导出任务入参的 shId 只作为服务端任务字段，租户以登录令牌为准
        dto.setShId(shId);
        if (dto.getExtractId() == null || dto.getType() == null) {
            return ResponseUtil.badArgument();
        }
        if (dto.getExportTitle() == null || dto.getExportTitle().trim().isEmpty()) {
            dto.setExportTitle("专家抽签导出");
        }
        exportTaskService.addTask(dto.getShId(), JsonUtils.objectToJson(dto), dto.getExportTitle(),
                TaskTypeEnum.EXPERT_EXTRACT_EXPORT, request);
        return ResponseUtil.ok();
    }

}
