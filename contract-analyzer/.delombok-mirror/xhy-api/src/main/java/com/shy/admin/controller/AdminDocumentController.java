package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.DocumentPreviewDto;
import com.shy.db.dto.DocumentSaveDto;
import com.shy.db.dto.DocumentSubmitDto;
import com.shy.db.dto.DocumentTemplateSaveDto;
import com.shy.db.service.DocumentSealService;
import com.shy.db.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 公文管理（发文）接口。Controller 保持薄层：只做参数校验、调 Service、包响应。
 * <p>
 * {@code shId}/{@code userId} 一律取登录态，**不接受入参**（防止越权指定协会）。
 */
@RestController
@RequestMapping("/admin/document")
@Tag(name = "公文管理-发文")
public class AdminDocumentController {

    @Resource
    private DocumentService documentService;
    @Resource
    private DocumentSealService documentSealService;

    @GetMapping("/list")
    @Operation(summary = "发文列表", parameters = {
            @Parameter(name = "keyword", description = "发文字号/标题模糊搜索"),
            @Parameter(name = "status", description = "0草稿 1签发中 2已签发 3已拒绝 4盖章中 5盖章失败；不传=流程侧状态"),
            @Parameter(name = "page", description = "页码"),
            @Parameter(name = "size", description = "每页数量（≤100）")
    })
    public Object list(@LoginInfo XhyPrincipal principal,
                       String keyword, Integer status,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(documentService.getDocumentList(principal.getShId(), principal.getUserId(),
                keyword, status, page, size));
    }

    @GetMapping("/detail")
    @Operation(summary = "发文详情")
    public Object detail(@LoginInfo XhyPrincipal principal, @RequestParam Long id) {
        // 先在详情页做盖章懒收敛（写库，只能走 WRITE 路由，所以不能塞进 getDocumentDetail 那个读方法）
        documentSealService.updateSealLazyConverge(principal.getShId(), id);
        return ResponseUtil.ok(documentService.getDocumentDetail(principal.getShId(), principal.getUserId(), id));
    }

    @GetMapping("/init")
    @Operation(summary = "新建/编辑初始化：模板列表 + 默认模板 + 建议文号")
    public Object init(@LoginInfo XhyPrincipal principal, Long templateId, Long applyTemplateId) {
        return ResponseUtil.ok(documentService.getDocumentInit(principal.getShId(), principal.getUserId(),
                templateId, applyTemplateId));
    }

    @PostMapping("/save")
    @Operation(summary = "保存发文（草稿/驳回重填暂存）")
    public Object save(@LoginInfo XhyPrincipal principal, @RequestBody DocumentSaveDto dto) {
        Long id = documentService.saveDocument(principal.getShId(), principal.getUserId(), dto);
        // 回传落库后的文号：前端要用归一化后的值刷新输入框（全角转半角会让原值对不上）
        Map<String, Object> result = new HashMap<>(2);
        result.put("id", id);
        result.put("docNo", dto.getDocNo());
        return ResponseUtil.ok(result);
    }

    @PostMapping("/submit")
    @Operation(summary = "提交发文（首次提交与驳回重填后重提同一入口）")
    @Idempotent
    public Object submit(@LoginInfo XhyPrincipal principal, @RequestBody DocumentSubmitDto dto) {
        return ResponseUtil.ok(documentService.submitDocument(principal.getShId(), principal.getUserId(), dto));
    }

    @PostMapping("/cancel")
    @Operation(summary = "撤回发文（回到草稿）")
    public Object cancel(@LoginInfo XhyPrincipal principal, @RequestParam Long id) {
        documentService.cancelDocument(principal.getShId(), principal.getUserId(), id);
        return ResponseUtil.ok();
    }

    @PostMapping("/preview")
    @Operation(summary = "预览公文（与出件共用同一套渲染与清洗）")
    public Object preview(@LoginInfo XhyPrincipal principal, @RequestBody DocumentPreviewDto dto) {
        return ResponseUtil.ok(documentService.getDocumentPreview(principal.getShId(), principal.getUserId(), dto));
    }

    @GetMapping("/download")
    @Operation(summary = "下载正式件与附件清单")
    public Object download(@LoginInfo XhyPrincipal principal, @RequestParam Long id) {
        return ResponseUtil.ok(documentService.getDocumentDownload(principal.getShId(), principal.getUserId(), id));
    }

    @PostMapping("/remove")
    @Operation(summary = "删除草稿（发文字号不回收）")
    public Object remove(@LoginInfo XhyPrincipal principal, @RequestParam Long id) {
        documentService.removeDocument(principal.getShId(), principal.getUserId(), id);
        return ResponseUtil.ok();
    }

    @GetMapping("/myRecord")
    @Operation(summary = "我的申请记录（只含本人拟稿）")
    public Object myRecord(@LoginInfo XhyPrincipal principal, Integer status,
                           @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(documentService.getMyRecord(principal.getShId(), principal.getUserId(),
                status, page, size));
    }

    @GetMapping("/template/list")
    @Operation(summary = "发文模板列表")
    public Object templateList(@LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(documentService.getTemplateList(principal.getShId()));
    }

    @PostMapping("/template/save")
    @Operation(summary = "保存发文模板（新增/编辑共用）")
    public Object templateSave(@LoginInfo XhyPrincipal principal, @RequestBody DocumentTemplateSaveDto dto) {
        return ResponseUtil.ok(documentService.saveTemplate(principal.getShId(), principal.getUserId(), dto));
    }

    @PostMapping("/template/remove")
    @Operation(summary = "删除发文模板（被公文引用时拒绝）")
    public Object templateRemove(@LoginInfo XhyPrincipal principal, @RequestParam Long id) {
        documentService.removeTemplate(principal.getShId(), principal.getUserId(), id);
        return ResponseUtil.ok();
    }

    @PostMapping("/pdf/regenerate")
    @Operation(summary = "重新生成正式件 PDF（已签发且无 PDF 时）")
    public Object regenerate(@LoginInfo XhyPrincipal principal, @RequestParam Long id, Long templateId) {
        return ResponseUtil.ok(documentService.updateRegeneratePdf(principal.getShId(), principal.getUserId(),
                id, templateId));
    }
}
