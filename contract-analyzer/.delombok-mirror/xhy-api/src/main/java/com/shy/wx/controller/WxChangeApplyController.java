package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyChangeApply;
import com.shy.db.entity.XhyChangeApplyConfig;
import com.shy.db.service.ChangeApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${minaCp.name}/wx/changeApply")
@Tag(name= "申请变更api")
public class WxChangeApplyController {

    @Resource
    private ChangeApplyService changeApplyService;

    @PostMapping("/changeJob")
    @Operation(summary = "会员等级变更申请", parameters = {
            @Parameter(name = "jobId", description = "要变更的会员等级id"),
            @Parameter(name = "memberId", description = "会员id"),
            @Parameter(name = "attachUrl", description = "申请证明材料"),
            @Parameter(name = "applyScanResource", description = "申请表扫描件（非必填）")
    })
    @Idempotent
    public Object changeJob(@RequestParam Integer shId, @RequestParam Integer jobId, @RequestParam Long memberId,
                            String attachUrl, String applyScanResource, @RequestUser Long applyUserId) {
        changeApplyService.applyChangeJob(shId, jobId, memberId, applyUserId, attachUrl, applyScanResource);
        return ResponseUtil.ok();
    }

    @PostMapping("/changeCompanyName")
    @Operation(summary = "单位名称变更申请", parameters = {
            @Parameter(name = "newCompanyName", description = "要变更的单位名称"),
            @Parameter(name = "memberId", description = "会员id"),
            @Parameter(name = "attachUrl", description = "申请证明材料")
    })
    @Idempotent
    public Object changeCompanyName(@RequestParam Integer shId, @RequestParam Long memberId, @RequestParam String newCompanyName,
                            String attachUrl, @RequestUser Long applyUserId) {
        changeApplyService.applyChangeCompanyName(shId, memberId, newCompanyName, applyUserId, attachUrl);
        return ResponseUtil.ok();
    }

    @PostMapping("/changeDelegateUser")
    @Operation(summary = "单位会员代表人变更申请（同时更新用户信息）", parameters = {
            @Parameter(name = "delegateUser", description = "申请变更的代表人信息，只用填表单信息"),
            @Parameter(name = "memberId", description = "单位会员id"),
            @Parameter(name = "attachUrl", description = "申请证明材料"),
            @Parameter(name = "applyScanResource", description = "申请表扫描件（非必填）")
    })
    @Idempotent
    public Object changeDelegateUser(@RequestParam Integer shId, @Validated @RequestBody UserFormDto delegateUser,
                             @RequestParam Long memberId, @RequestUser Long applyUserId, String attachUrl, String applyScanResource) {
        changeApplyService.applyDelegateUser(shId, delegateUser, memberId, applyUserId, attachUrl, applyScanResource);
        return ResponseUtil.ok();
    }

    @PostMapping("/changeContactUsers")
    @Operation(summary = "单位会员联络人变更申请（覆盖原本联络人信息）", parameters = {
            @Parameter(name = "contactUsers", description = "要变更的联络人信息集合，只用填表单信息"),
            @Parameter(name = "memberId", description = "会员id"),
            @Parameter(name = "attachUrl", description = "申请证明材料"),
            @Parameter(name = "applyScanResource", description = "申请表扫描件（非必填）")
    })
    @Idempotent
    public Object changeUser(@RequestParam Integer shId, @Validated @RequestBody List<UserFormDto> contactUsers,
                             @RequestParam Long memberId, @RequestUser Long applyUserId, String attachUrl, String applyScanResource) {
        changeApplyService.applyChangeContactUsers(shId, contactUsers, memberId, applyUserId, attachUrl, applyScanResource);
        return ResponseUtil.ok();
    }

    @PostMapping("/changeBranch")
    @Operation(summary = "申请分支机构变更申请")
    @Idempotent
    public Object changeBranch(@RequestParam Integer shId, @RequestParam Integer branchId, @RequestParam Integer jobId,
                               @RequestParam Long memberId, String attachUrl, @RequestUser Long applyUserId) {
        changeApplyService.applyChangeBranch(shId, branchId, jobId, memberId, applyUserId, attachUrl);
        return ResponseUtil.ok();
    }

    @PostMapping("/getConfig")
    @Operation(summary = "配置信息")
    public Object getConfig(@RequestParam Integer shId, @RequestParam Integer changeType) {
        XhyChangeApplyConfig config = changeApplyService.getConfig(shId, changeType);
        return ResponseUtil.ok(config);
    }

    @GetMapping("/detail")
    @Operation(summary = "变更申请详情")
    public ApiResult<XhyChangeApply> detail(@RequestParam Integer applyId) {
        return ApiResult.ok(changeApplyService.detail(applyId));
    }

    @GetMapping("/myList")
    @Operation(summary = "我的会员变更申请记录")
    public Object myList(@RequestParam Integer shId, @RequestUser Long applyUserId,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = changeApplyService.getMyApplyList(shId, applyUserId, page, size);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/todoStatus")
    @Operation(summary = "我的变更申请待办状态（是否存在待缴费节点）")
    public Object todoStatus(@RequestParam Integer shId, @RequestUser Long applyUserId) {
        return ResponseUtil.ok(changeApplyService.getMyTodoStatus(shId, applyUserId));
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消变更申请（仅审核中、未支付时允许）")
    @Idempotent
    public Object cancel(@RequestParam Integer shId, @RequestParam Integer applyId, @RequestUser Long applyUserId) {
        changeApplyService.cancelApply(shId, applyId, applyUserId);
        return ResponseUtil.ok();
    }

    @GetMapping("/payInfo")
    @Operation(summary = "获取会员等级变更缴费节点信息（动态金额）")
    public Object payInfo(@RequestParam Integer shId, @RequestParam Integer applyId, @RequestUser Long applyUserId) {
        ProcessUserBo info = changeApplyService.getJobChangePayInfo(shId, applyId, applyUserId);
        return ResponseUtil.ok(info);
    }

    @GetMapping("/getApplyDoc")
    @Operation(summary = "下载会员等级变更申请表（会员信息+目标等级，复用入会申请表模板）")
    public Object getApplyDoc(@RequestParam Integer shId, @RequestParam Long memberId, @RequestParam Integer jobId) {
        return ResponseUtil.ok(changeApplyService.genJobChangeApplyDoc(shId, memberId, jobId));
    }

    @PostMapping("/getDelegateApplyDoc")
    @Operation(summary = "下载更换代表人申请表（已入库会员资料+本次填写的代表人）")
    public Object getDelegateApplyDoc(@RequestParam Integer shId, @RequestParam Long memberId,
                                      @Validated @RequestBody UserFormDto delegateUser, @RequestUser Long applyUserId) {
        return ResponseUtil.ok(changeApplyService.genDelegateApplyDoc(shId, memberId, applyUserId, delegateUser));
    }

    @PostMapping("/getContactApplyDoc")
    @Operation(summary = "下载更换联络人申请表（已入库会员资料+本次填写的联络人）")
    public Object getContactApplyDoc(@RequestParam Integer shId, @RequestParam Long memberId,
                                     @Validated @RequestBody List<UserFormDto> contactUsers, @RequestUser Long applyUserId) {
        return ResponseUtil.ok(changeApplyService.genContactApplyDoc(shId, memberId, applyUserId, contactUsers));
    }

}
