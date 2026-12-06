package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyNoJobLevelConfig;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.service.XhyNoService;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author PC
 */
@RequestMapping("/admin/noRule/")
@RestController
@Tag(name = "编号规则管理")
public class AdminNoRuleController {

    private final XhyNoService certNoService;

    public AdminNoRuleController(XhyNoService noRuleService) {
        this.certNoService = noRuleService;
    }

    @GetMapping("getNoJobLevelRoleList")
    @Operation(summary="获取用于制作会员编号规则职级映射的角色列表")
    public Object getNoJobLevelRoleList(@RequestShId Integer shId) {
        List<XhyNoJobLevelConfig> list = certNoService.getNoJobLevelRoleList(shId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("varFields")
    @Operation(summary = "获取变量可用字段")
    public Object varFields(@RequestShId Integer shId, @RequestParam Integer noRuleType, @RequestParam Long subjectId) {
        List<FormFieldBo> list = certNoService.varFields(shId, subjectId, noRuleType);
        return ResponseUtil.ok(list);
    }

    @PostMapping("addNoRule")
    @Operation(summary = "添加一条编号规则")
    public Object addNoRule(@RequestBody XhyNoRule noRule) {
        certNoService.addOne(noRule);
        return ResponseUtil.ok();
    }

    @GetMapping("noRuleDetail")
    @Operation(summary = "规则详情")
    public Object noRuleDetail(@RequestParam Integer id, @RequestShId Integer shId) {
        XhyNoRule certNo = certNoService.noRuleDetail(id, shId);
        return ResponseUtil.ok(certNo);
    }

    @PostMapping("updateNoRule")
    @Operation(summary = "修改一条编号规则")
    public Object updateNoRule(@RequestBody XhyNoRule certNo) {
        certNoService.updateOne(certNo);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteNoRule")
    @Operation(summary = "删除一条编号规则")
    public Object deleteNoRule(@RequestParam Integer id, @RequestShId Integer shId) {
        certNoService.deleteOne(id, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("getNoRules")
    @Operation(summary = "获取编号规则")
    public Object getNoRules(@RequestShId Integer shId, @RequestParam Integer noRuleType, @RequestParam(required = false) Long subjectId,
                             @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = certNoService.getNoRuleList(shId, noRuleType, subjectId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("move")
    @Operation(summary = "移动编号规则")
    public Object moveNoRule(@RequestParam Integer id, @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        certNoService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

}
