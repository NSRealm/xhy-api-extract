package com.shy.minaAdmin.controller;


import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.bo.MemberApplySetting;
import com.shy.db.dao.ZpHelpDocMapper;
import com.shy.db.entity.TkApplyDescribe;
import com.shy.db.entity.XhyMemberApplyType;
import com.shy.db.entity.ZpHelpDoc;
import com.shy.db.service.UserApplyConfigService;
import com.shy.db.service.UserApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/minaAdmin/user_apply_config")
@Tag(name= "入会申请&企业入驻相关api")
public class MinaAdminMemberApplyConfigController {

    @Resource
    private UserApplyConfigService userApplyConfigService;
    @Autowired
    private UserApplyService userApplyService;
    @Autowired
    private ZpHelpDocMapper helpDocMapper;

    @PostMapping("updateApplyConfig")
    @Operation(summary = "编辑入会申请流程")
    public Object updateApplyConfig(@RequestBody MemberApplySetting applySetting,@RequestParam Integer shId){
        userApplyConfigService.updateApplyConfig(shId, applySetting);
        return ResponseUtil.ok();
    }

    @GetMapping("describe/template")
    @Operation(summary = "获取入会申请前言模板")
    public Object template() {
        ZpHelpDoc doc = new ZpHelpDoc();
        doc.setType(2);
        return ResponseUtil.ok(helpDocMapper.selectLimitOne(doc, null, null));
    }

    @GetMapping("/getApplyDescribeDetail")
    @Operation(summary = "获取入会申请前言/结语")
    public Object getApplyDescribeDetail(@RequestParam Integer shId) {
        TkApplyDescribe desc = userApplyConfigService.getApplyDescribeByShId(shId);
        return ResponseUtil.ok(desc);
    }

    @PostMapping("/addApplyDescribe")
    @Operation(summary = "保存入会申请前言/结语")
    public Object addApplyDescribe(TkApplyDescribe desc) {
        if (desc.getShId() == null) {
            return ResponseUtil.badArgument();
        }

        desc.setDescribeType(TkApplyDescribe.DESCRIBE_TYPE_JOIN);
        userApplyConfigService.addApplyDescribe(desc);

        return ResponseUtil.ok(desc);
    }

    @PostMapping("/updateApplyDescribe")
    @Operation(summary = "编辑入会申请前言/结语")
    public Object updateApplyDescribe(TkApplyDescribe desc) {
        if (desc.getShId() == null || desc.getId() == null) {
            return ResponseUtil.badArgument();
        }

        desc.setDescribeType(TkApplyDescribe.DESCRIBE_TYPE_JOIN);
        userApplyConfigService.updateApplyDescribe(desc);
        return ResponseUtil.ok("修改成功");
    }

    @GetMapping("/getAnswerDetail")
    @Operation(summary = "获取用户申请的表单答卷")
    public Object getAnswerListByOpenId(@RequestParam Long applyId,@RequestParam(defaultValue = "false") Boolean showAll) {
        Map<String, Object> map = userApplyService.getAnswerListByApplyId(applyId, showAll);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/refuse")
    @Operation(summary = "入会/入驻审核拒绝")
    public Object refuse(@RequestParam Integer shId, @RequestParam(defaultValue = "您的申请已被拒绝，可以联系秘书处!") String reason,
                         @RequestParam Long applyId) {
        userApplyService.refuse(shId, reason, applyId);
        return ResponseUtil.ok();
    }

    @PostMapping("/ignore")
    @Operation(summary = "入会/入驻审核忽略")
    public Object ignore(@RequestParam Long applyId) {
        userApplyService.ignore(applyId);
        return ResponseUtil.ok();
    }

    @GetMapping("/exportApplyInfoToWord")
    public Object exportApplyInfoToWord(@RequestParam Integer shId, @RequestParam Long applyId) {
        String result = userApplyConfigService.exportUserInfoToWordNew(shId, applyId);

        return ResponseUtil.ok(result);
    }

    @GetMapping("applyTypes")
    @Operation(summary = "获取入会申请类型列表")
    public Object applyTypes(@RequestParam Integer shId){
        List<XhyMemberApplyType> applyTypes = userApplyConfigService.getApplyTypes(shId, null);
        return ResponseUtil.ok(applyTypes);
    }

    @PostMapping("addApplyType")
    @Operation(summary = "增加入会申请类型")
    public Object addApplyType(@RequestBody @Validated(Valid.Create.class) XhyMemberApplyType applyType){
        userApplyConfigService.addApplyType(applyType);
        return ResponseUtil.ok();
    }

    @PostMapping("updateApplyType")
    @Operation(summary = "修改入会申请类型")
    public Object updateApplyType(@RequestBody @Validated(Valid.Update.class) XhyMemberApplyType applyType){
        userApplyConfigService.updateApplyType(applyType);
        return ResponseUtil.ok();
    }

    @PostMapping("updateApplyEnable")
    @Operation(summary = "修改入会申请类型")
    public Object updateApplyType(@RequestParam Integer id){
        userApplyConfigService.updateApplyEnable(id);
        return ResponseUtil.ok();
    }

}
