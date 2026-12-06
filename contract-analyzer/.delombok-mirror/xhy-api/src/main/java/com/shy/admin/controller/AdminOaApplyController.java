package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.OaApplyService;
import com.shy.db.vo.ProcessFormSubmitVo;
import com.shy.db.vo.XhyOaApplyVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/oa/apply")
@Tag(name = "oa申请api")
public class AdminOaApplyController {

    @Resource
    private OaApplyService oaApplyService;

    @GetMapping("/getLastApply")
    @Operation(summary = "获取最后一次申请详情")
    public Object getLastApply(@RequestShId Integer shId, @RequestUser Long userId,@RequestParam Long templateId) {
        XhyOaApplyVo record = oaApplyService.getLastApply(shId, userId, templateId);
        return ResponseUtil.ok(record);
    }

    @GetMapping("/getMyApply")
    @Operation(summary = "我的申请记录列表")
    public Object getMyApply(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer limit,
                             @RequestShId Integer shId,
                             @RequestUser Long userId,
                             @RequestParam(required = false) Long templateId) {
        HashMap<String, Object> map = oaApplyService.getMyApply(shId, userId, page, limit, templateId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/applyDetail")
    @Operation(summary = "申请详情")
    public Object applyDetail(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(oaApplyService.applyDetail(shId, id));
    }

    @PostMapping("/submit")
    @Operation(summary = "表单提交")
    @Idempotent
    public Object submit(@RequestBody @Validated ProcessFormSubmitVo processFormSubmitVo,
                         @LoginInfo XhyPrincipal principal) {
        // 发起分会只认登录身份的当前机构，不接受前端传值
        processFormSubmitVo.setApplyBranchId(resolveApplyBranchId(principal));
        oaApplyService.submit(processFormSubmitVo);
        return ResponseUtil.ok();
    }

    @PostMapping("/reSubmit")
    @Operation(summary = "驳回重提")
    @Idempotent
    public Object reSubmit(@RequestBody @Validated ProcessFormSubmitVo processFormSubmitVo,
                           @LoginInfo XhyPrincipal principal) {
        // 重提不重算分会：沿用原申请的值，避免用户切换身份后同一张申请漂到别的分会
        oaApplyService.reSubmit(processFormSubmitVo);
        return ResponseUtil.ok();
    }

    private Integer resolveApplyBranchId(XhyPrincipal principal) {
        if (principal == null || principal.getAdminBranch() <= 0) {
            return 0;
        }
        return principal.getAdminBranch();
    }

    @PostMapping("/cancel")
    @Operation(summary = "表单撤销")
    public Object cancel(@RequestParam Long formApplyId, @RequestUser Long userId,
                         @RequestShId Integer shId) {
        oaApplyService.cancel(formApplyId, userId, shId);
        return ResponseUtil.ok();
    }


}
