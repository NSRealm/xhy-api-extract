package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkApplyDescribe;
import com.shy.db.service.MemberDepartApplyTypeService;
import com.shy.db.service.UserApplyConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/admin/memberDepartApplyType")
@Tag(name = "退会申请字段配置api")
public class AdminMemberDepartApplyTypeController {

    @Resource
    private MemberDepartApplyTypeService memberDepartApplyTypeService;
    @Resource
    private UserApplyConfigService userApplyConfigService;

    @GetMapping("/applyTypes")
    @Operation(summary = "获取退会申请类型列表")
    public Object applyTypes(@RequestShId Integer shId) {
        return ResponseUtil.ok(memberDepartApplyTypeService.applyTypes(shId));
    }

    @GetMapping("/chosenAbleFields")
    @Operation(summary = "获取可重新添加的退会默认字段")
    public Object chosenAbleFields(@RequestShId Integer shId, @RequestParam Long formId) {
        return ResponseUtil.ok(memberDepartApplyTypeService.getChosenAbleDefaultFields(shId, formId));
    }

    @PostMapping("/updateDocTemplate")
    @Operation(summary = "上传或删除退会申请Word模板")
    public Object updateDocTemplate(@RequestShId Integer shId, @RequestParam Integer id,
                                    @RequestParam(required = false) String docTemplate) {
        memberDepartApplyTypeService.updateDocTemplate(shId, id, docTemplate);
        return ResponseUtil.ok();
    }

    @GetMapping("/getDescribe")
    @Operation(summary = "获取退会申请前言/结语")
    public Object getDescribe(@RequestShId Integer shId) {
        return ResponseUtil.ok(userApplyConfigService.getApplyDescribeByShId(shId, TkApplyDescribe.DESCRIBE_TYPE_DEPART));
    }

    @PostMapping("/addDescribe")
    @Operation(summary = "保存退会申请前言/结语")
    public Object addDescribe(TkApplyDescribe desc, @RequestShId Integer shId) {
        if (desc == null) {
            return ResponseUtil.badArgument();
        }
        // 前言/结语始终落到登录租户，忽略表单里传入的 shId
        desc.setShId(shId);
        desc.setDescribeType(TkApplyDescribe.DESCRIBE_TYPE_DEPART);
        userApplyConfigService.addApplyDescribe(desc);
        return ResponseUtil.ok(desc);
    }

    @PostMapping("/updateDescribe")
    @Operation(summary = "编辑退会申请前言/结语")
    public Object updateDescribe(TkApplyDescribe desc, @RequestShId Integer shId) {
        if (desc == null || desc.getId() == null) {
            return ResponseUtil.badArgument();
        }
        // 前言/结语始终落到登录租户，忽略表单里传入的 shId
        desc.setShId(shId);
        desc.setDescribeType(TkApplyDescribe.DESCRIBE_TYPE_DEPART);
        userApplyConfigService.updateApplyDescribe(desc);
        return ResponseUtil.ok("修改成功");
    }
}
