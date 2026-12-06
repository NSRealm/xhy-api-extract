package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyApplyTemplate;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.service.ApplyTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/admin/apply/template")
@Tag(name = "申请中心模板")
public class AdminApplyTemplateController {

    @Resource
    private ApplyTemplateService applyTemplateService;

    @GetMapping("/list")
    @Operation(summary = "申请中心模板列表")
    public Object list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @RequestShId Integer shId,
                       @RequestParam(required = false) Integer applyRole) {
        return ResponseUtil.ok(applyTemplateService.pageList(shId, page, limit, applyRole));
    }

    @PostMapping("/save")
    @Operation(summary = "新增或编辑申请中心模板")
    public Object save(@RequestBody @Validated XhyApplyTemplate template, @RequestShId Integer shId) {
        template.setShId(shId);
        applyTemplateService.addOrUpdate(template, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/online")
    @Operation(summary = "启用/停用申请中心模板")
    public Object online(@RequestParam Long id, @RequestParam Boolean online, @RequestShId Integer shId) {
        applyTemplateService.online(id, online, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除申请中心模板")
    public Object delete(@RequestShId Integer shId, @RequestParam Long id) {
        applyTemplateService.delete(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("/move")
    @Operation(summary = "申请中心模板排序")
    public Object move(@RequestParam Long id, @RequestParam(defaultValue = "1") Integer sortOrder,
                       @RequestShId Integer shId) {
        applyTemplateService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("applyEnableTemplates")
    @Operation(summary = "获取可申请的模板")
    public Object applyEnableTemplates(@RequestShId Integer shId, @LoginInfo XhyPrincipal principal){
        List<XhyApplyTemplate> applyTemplates = applyTemplateService.applyEnableTemplates(shId, principal);
        return ResponseUtil.ok(applyTemplates);
    }
}
