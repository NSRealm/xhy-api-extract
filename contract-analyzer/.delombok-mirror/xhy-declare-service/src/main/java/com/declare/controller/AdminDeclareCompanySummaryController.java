package com.declare.controller;

import com.declare.entity.dto.CompanySummaryBatchDownloadDto;
import com.declare.entity.dto.CompanySummaryTemplateSaveDto;
import com.declare.service.DeclareCompanySummaryService;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 【adminApi】项目申报-单位审核汇总表
 *
 * @since 2026-11-25
 */
@RestController
@RequestMapping("/admin/declaration/companySummary")
@Tag(name = "【adminApi】项目申报-单位审核汇总表")
public class AdminDeclareCompanySummaryController {

    @Resource
    private DeclareCompanySummaryService companySummaryService;

    @GetMapping("/page")
    @Operation(summary = "单位审核汇总表看板列表")
    public Object page(@RequestShId Integer shId,
                       @RequestParam Long declarationId,
                       @RequestParam Long nodeId,
                       @RequestParam(required = false) List<Long> companyIds,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size) {
        // 分页参数与状态口径在 Service 内统一兜底，Controller 只做接收
        return ResponseUtil.ok(companySummaryService.page(shId, declarationId, nodeId, companyIds, status, page, size));
    }

    @GetMapping("/template")
    @Operation(summary = "取单位审核节点的汇总表模版")
    public Object getTemplate(@RequestShId Integer shId,
                              @RequestParam Long declarationId,
                              @RequestParam Long nodeId) {
        return ResponseUtil.ok(companySummaryService.getTemplate(shId, declarationId, nodeId));
    }

    @PostMapping("/template")
    @Operation(summary = "保存（新增或替换）单位审核节点的汇总表模版")
    public Object saveTemplate(@RequestShId Integer shId, @RequestBody CompanySummaryTemplateSaveDto dto) {
        AssertUtils.error(dto == null, "参数错误：未提交模版信息");
        return ResponseUtil.ok(companySummaryService.saveTemplate(shId, dto.getDeclarationId(), dto.getNodeId(),
                dto.getDocName(), dto.getDocUrl()));
    }

    @DeleteMapping("/template")
    @Operation(summary = "删除单位审核节点的汇总表模版")
    public Object deleteTemplate(@RequestShId Integer shId,
                                 @RequestParam Long declarationId,
                                 @RequestParam Long nodeId) {
        companySummaryService.deleteTemplate(shId, declarationId, nodeId);
        return ResponseUtil.ok();
    }

    @PostMapping("/template/delete")
    @Operation(summary = "删除单位审核节点的汇总表模版（POST 兼容写法）")
    public Object deleteTemplateByPost(@RequestShId Integer shId,
                                       @RequestParam Long declarationId,
                                       @RequestParam Long nodeId) {
        companySummaryService.deleteTemplate(shId, declarationId, nodeId);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchDownload")
    @Operation(summary = "批量下载已提交的盖章汇总表（提交导出任务，完成后到导出列表下载）")
    public Object batchDownload(@RequestShId Integer shId,
                                @RequestBody CompanySummaryBatchDownloadDto dto,
                                @LoginInfo XhyPrincipal principal) {
        AssertUtils.error(dto == null, "参数错误：未提交下载条件");
        return ResponseUtil.ok(companySummaryService.submitExportTask(shId, dto.getDeclarationId(), dto.getNodeId(),
                dto.getCompanyIds(), principal));
    }

}
