package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MemberApplyDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/9/27
 * @desc
 */
@RestController
@RequestMapping("mms/userApply")
@Tag(name= "mms入会申请api")
public class MmsUserApplyController {

    @Autowired
    private JobService jobService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private UserApplyService userApplyService;
    @Resource
    private UserApplyConfigService userApplyConfigService;
    @Autowired
    private UserIndustryService userIndustryService;
    @Autowired
    private ProcessTemplateService processTemplateService;

    @GetMapping("applyRecords")
    @Operation(summary = "入会申请提交记录")
    public Object applyRecords(@RequestParam Integer shId, @RequestUser Long userId) {
        Map<String,Object> map = userApplyService.getApplyRecordsByUserId(shId, userId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("applyDescription")
    @Operation(summary = "申请前言")
    public Object applyDescription(@RequestParam Integer shId){
        TkApplyDescribe detail = userApplyConfigService.getApplyDescribeByShId(shId);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("/getAnswerDetail")
    @Operation(summary = "获取用户申请的表单答卷")
    public Object getAnswerListByOpenId(@RequestParam Long applyId) {
        Map<String, Object> map = userApplyService.getAnswerListByApplyId(applyId, true);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/getApplyRecord")
    @Operation(summary = "根据id获取申请记录")
    public Object getApplyDetail(@RequestParam Long applyId) {
        XhyMemberApply memberApply = userApplyService.getByIdWithProcess(applyId);
        return ResponseUtil.ok(memberApply);
    }

    @GetMapping("applyTypes")
    @Operation(summary = "获取入会申请类型列表")
    public Object applyTypes(@RequestParam Integer shId){
        List<XhyMemberApplyType> applyTypes = userApplyConfigService.getApplyTypes(shId, true);
        return ResponseUtil.ok(applyTypes);
    }

    @GetMapping("/getApplyJobInfo")
    @Operation(summary = "获取申请的职务信息")
    public Object getApplyJobInfo(@RequestParam Integer shId, @RequestParam Long applyId) {
        TKJob applyJobInfo = userApplyService.getApplyJobInfo(shId, applyId);
        return ResponseUtil.ok(applyJobInfo);
    }

    /**
     * 入会字段
     */
    @GetMapping("/applyFields")
    @Operation(summary = "入会字段")
    public Object applyFields( @RequestParam Integer shId,@RequestParam Long formId,
                               @RequestUser Long myUserId,  Long applyId, Long practitionerType) {
        List<FormPageBo> applyFields = userApplyConfigService.getApplyPageFields(shId, myUserId, formId, applyId,practitionerType);
        return ResponseUtil.ok(applyFields);
    }

    @GetMapping("/branchList")
    @Operation(summary = "分支机构列表")
    public Object getBranchList(@RequestParam Integer shId, Integer branchType) {
        List<TkChamberBranch> list = chamberBranchService.getChamberBranchesOnline(shId, branchType, null);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/memberApplyBranchList")
    @Operation(summary = "入会申请可选所属列表")
    public Object getMemberApplyBranchList(@RequestParam Integer shId, @RequestParam Integer memberType) {
        List<TkChamberBranch> list = chamberBranchService.getMemberApplyBranchList(shId, memberType);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/offerBranchList")
    @Operation(summary = "可申请任职机构列表")
    public Object getOfferBranchList(@RequestParam Integer shId, @RequestParam Integer memberType) {
        List<TkChamberBranch> list = chamberBranchService.getOfferApplyBranchList(shId, memberType);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/jobs")
    @Operation(summary = "申请职务")
    public Object jobs(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId,
                       @RequestParam(defaultValue = "1") Integer showType,
                       @RequestParam(defaultValue = "1") Integer type) {
        List<TKJob> jobs = jobService.getApplyJobs(shId, branchId, showType, type);
        return ResponseUtil.ok(jobs);
    }

    @GetMapping("/industryTags")
    @Operation(summary = "行业标签")
    public Object getIndustryList(@RequestParam Integer shId, @RequestParam(defaultValue = "false") Boolean used) {
        List<XhyClassification> list = userIndustryService.getListByShIdWithMember(shId, used);
        return ResponseUtil.ok(list);
    }


    @PostMapping("commit")
    @Operation(summary = "提交入会申请")
    @Idempotent
    public Object commit(@RequestBody @Validated MemberApplyDto dto, @LoginInfo XhyPrincipal principal) throws IllegalAccessException {

        Map<String, Object> data = userApplyService.insertChamberApplyProcess(dto, principal);

        return ResponseUtil.ok(data);
    }

    @PostMapping("uploadApplyScanResource")
    @Operation(summary = "上传申请扫描件")
    @Idempotent
    public Object uploadApplyScanResource(@RequestParam Long memberApplyId, @RequestParam String applyScanResource,@RequestParam Long myUserId) {
        return ResponseUtil.ok(userApplyService.uploadApplyScanResource(memberApplyId, applyScanResource, myUserId));
    }

    @PostMapping("getApplyDoc")
    @Operation(summary = "根据填写的字段答案，获取申请表")
    @Idempotent(ttlSeconds = 600)
    public Object getApplyDoc(@RequestBody List<FormFieldBo> formAnswers, @RequestParam Integer shId, @RequestParam Integer memberType,
                              @RequestParam(defaultValue = "0") Long practitionerType, @RequestParam String applySubject) {
        String applyDoc = userApplyConfigService.genApplyDoc(shId, memberType, practitionerType, applySubject, formAnswers);
        return ResponseUtil.ok(applyDoc);
    }

    @GetMapping("getApplyDocByApplyId")
    @Operation(summary = "根据提交记录的id，获取申请表")
    public Object getApplyDoc(@RequestParam Integer shId, @RequestParam Long applyId) {
        String applyDoc = userApplyConfigService.getApplyDocByApplyId(shId, applyId);
        return ResponseUtil.ok(applyDoc);
    }

    @GetMapping("getProcessInfo")
    public Object getProcessInfo(@RequestParam Integer shId, @RequestParam Integer memberType,@RequestParam(defaultValue = "11") Integer applyType) {
        List<ProcessNodeBo> processInfo = processTemplateService.getMemberApplyNodes(shId, memberType, applyType);
        return ResponseUtil.ok(processInfo);
    }

    /**
     * 获取未结束的申请记录
     * @param shId
     * @param userId
     * @return
     */
    @GetMapping("/getUnfinishedRecord")
    @Operation(summary = "获取未结束的申请记录")
    public Object getUnfinishedRecord(@RequestParam Integer shId, @RequestUser(false) Long userId,
                                      @RequestParam(defaultValue = "11")Integer applyType) {
        XhyMemberApply unfinishedRecord = userApplyService.getUnfinishedRecord(shId, userId, applyType);
        return ResponseUtil.ok(unfinishedRecord);
    }

    /**
     * 撤回入会申请
     * @param applyId
     * @param userId
     * @return
     */
    @GetMapping("/revokeApply")
    @Operation(summary = "用户撤回申请")
    public Object revokeApply(@RequestParam Long applyId, @RequestUser Long userId) {
        userApplyService.revokeApply(applyId, userId);
        return ResponseUtil.ok();
    }
}
