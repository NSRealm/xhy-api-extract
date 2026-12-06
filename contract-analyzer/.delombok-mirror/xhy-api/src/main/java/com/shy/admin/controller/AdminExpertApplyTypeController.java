package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyExpertApplyType;
import com.shy.db.service.ExpertApplyTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 专家类型维护（秘书处）。
 * <p>
 * 专家类型只是"申请入库时可选哪些类型"的配置：类型名称、关联的人员类型、该类型的申请表模板。
 * 字段不在这里配——该类型的资料字段来自它关联的人员类型表单（在人员类型的字段管理里维护），
 * 专家属性字段是全局专家表单上那一份通用配置。
 */
@RestController
@RequestMapping("admin/expertApplyType")
@Tag(name = "专家类型api")
public class AdminExpertApplyTypeController {

    @Autowired
    private ExpertApplyTypeService expertApplyTypeService;

    @GetMapping("list")
    @Operation(summary = "专家类型列表；enable 只看启用")
    public Object list(@LoginInfo XhyPrincipal principal, Boolean enable) {
        return ResponseUtil.ok(expertApplyTypeService.getList(principal.getShId(), enable));
    }

    @PostMapping("add")
    @Operation(summary = "新增专家类型（关联一个人员类型）")
    public Object add(@LoginInfo XhyPrincipal principal, @RequestBody XhyExpertApplyType applyType) {
        return ResponseUtil.ok(expertApplyTypeService.add(principal.getShId(),
                applyType.getTypeName(), applyType.getActorTypeId()));
    }

    @PostMapping("update")
    @Operation(summary = "改名称 / 启停 / 软删 / 上传该类型的申请表模板")
    public Object update(@LoginInfo XhyPrincipal principal, @RequestBody XhyExpertApplyType applyType) {
        expertApplyTypeService.update(principal.getShId(), applyType);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    @Operation(summary = "调整顺序（默认专家类型恒占第一位，不参与重排）")
    public Object move(@LoginInfo XhyPrincipal principal, @RequestParam Long id, @RequestParam Integer sortOrder) {
        expertApplyTypeService.move(principal.getShId(), id, sortOrder);
        return ResponseUtil.ok();
    }

    @GetMapping("docTemplate")
    @Operation(summary = "取该类型的申请表模板；没配则返回全局专家表单的模板")
    public Object docTemplate(@LoginInfo XhyPrincipal principal, @RequestParam Long actorTypeId) {
        return ResponseUtil.ok(expertApplyTypeService.getDocTemplate(principal.getShId(), actorTypeId));
    }

    @PostMapping("saveDocTemplate")
    @Operation(summary = "上传该类型的申请表模板（传模板文件地址，文件先由上传链路落到 COS）")
    public Object saveDocTemplate(@LoginInfo XhyPrincipal principal, @RequestParam Long actorTypeId,
                                 @RequestParam String docTemplate) {
        expertApplyTypeService.saveDocTemplate(principal.getShId(), actorTypeId, docTemplate);
        return ResponseUtil.ok();
    }
}
