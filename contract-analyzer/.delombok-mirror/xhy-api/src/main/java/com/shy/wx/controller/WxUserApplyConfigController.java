package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MemberApplyDto;
import com.shy.db.dto.MultiApplyDto;
import com.shy.db.entity.TkApplyDescribe;
import com.shy.db.entity.XhyMemberApplyType;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.service.StatisticsReportTemporaryService;
import com.shy.db.service.UserApplyConfigService;
import com.shy.db.service.UserApplyService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 */
@RestController
@RequestMapping("${minaCp.name}/wx/user_apply_config")
public class WxUserApplyConfigController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxUserApplyConfigController.class);
    @Resource
    private UserApplyConfigService userApplyConfigService;
    @Resource
    private UserApplyService userApplyService;
    @Resource
    private ProcessTemplateService processTemplateService;

    @GetMapping("applyTypes")
    @Operation(summary = "获取入会申请类型列表")
    public Object applyTypes(@RequestParam Integer shId) {
        List<XhyMemberApplyType> applyTypes = userApplyConfigService.getApplyTypes(shId, true);
        return ResponseUtil.ok(applyTypes);
    }

    @GetMapping("/applyFields")
    @ApiDeprecated(version = "3.2.3")
    public Object applyFields(@RequestParam Integer shId, @RequestParam Long formId, @RequestUser Long myUserId, Long applyId) {
        Map<Long, List<List<FormFieldBo>>> applyFields = userApplyConfigService.getApplyFields(shId, myUserId, formId, applyId);
        return ResponseUtil.ok(applyFields);
    }

    @GetMapping("/applyPageFields")
    public Object applyPageFields(@RequestParam Integer shId, @RequestParam Long formId, @RequestUser Long myUserId, Long applyId, Long practitionerType) {
        List<FormPageBo> applyFields = userApplyConfigService.getApplyPageFields(shId, myUserId, formId, applyId, practitionerType);
        return ResponseUtil.ok(applyFields);
    }

    @GetMapping("/home_desc")
    public Object getDesc(@RequestParam Integer shId) {
        TkApplyDescribe desc = userApplyConfigService.getUserApplyDesc(shId);
        return ResponseUtil.ok(desc);
    }

    @GetMapping("/getApplyById")
    public Object getApplyById(@RequestParam Long applyId) {
        return ResponseUtil.ok(userApplyService.getByIdWithProcess(applyId));
    }

    @PostMapping("commit")
    @Idempotent
    public Object commit(@RequestBody @Validated MemberApplyDto dto, @LoginInfo XhyPrincipal principal) throws IllegalAccessException {
        Map<String, Object> data = userApplyService.insertChamberApplyProcess(dto, principal);
        return ResponseUtil.ok(data);
    }

    @PostMapping("uploadApplyScanResource")
    @Idempotent
    public Object uploadApplyScanResource(@RequestParam Long memberApplyId, @RequestParam String applyScanResource, @RequestUser Long myUserId) {
        return ResponseUtil.ok(userApplyService.uploadApplyScanResource(memberApplyId, applyScanResource, myUserId));
    }

    @PostMapping("multiApply")
    @Idempotent
    public Object multiApply(@RequestBody MultiApplyDto multiApply) {
        return ResponseUtil.unSupport();
    }

    @PostMapping("getApplyDoc")
    @Idempotent(ttlSeconds = 600)
    public Object getApplyDoc(@RequestBody List<FormFieldBo> formAnswers, @RequestParam Integer shId, @RequestParam Integer memberType, @RequestParam(defaultValue = "0") Long practitionerType, @RequestParam String applySubject) {
        String applyDoc = userApplyConfigService.genApplyDoc(shId, memberType, practitionerType, applySubject, formAnswers);
        return ResponseUtil.ok(applyDoc);
    }

    @GetMapping("getApplyDocByApplyId")
    public Object getApplyDoc(@RequestParam Integer shId, @RequestParam Long applyId) {
        String applyDoc = userApplyConfigService.getApplyDocByApplyId(shId, applyId);
        return ResponseUtil.ok(applyDoc);
    }

    @GetMapping("getProcessInfo")
    public Object getProcessInfo(@RequestParam Integer shId, @RequestParam Integer memberType, @RequestParam(defaultValue = "11") Integer applyType) {
        List<ProcessNodeBo> processInfo = processTemplateService.getMemberApplyNodes(shId, memberType, applyType);
        return ResponseUtil.ok(processInfo);
    }
}
