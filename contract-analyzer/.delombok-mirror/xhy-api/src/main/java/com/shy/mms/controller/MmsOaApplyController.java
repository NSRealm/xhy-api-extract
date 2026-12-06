package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.OaApplyService;
import com.shy.db.vo.ProcessFormSubmitVo;
import com.shy.db.vo.XhyOaApplyVo;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author zhaoli
 * @Description mms端api
 * @createTime 2024年01月22日 10:40:00
 */
@RestController
@RequestMapping("/mms/oa/apply")
public class MmsOaApplyController {

    @Resource
    private OaApplyService oaApplyService;

    @GetMapping("/list")
    @Operation(summary = "上线的流程表单")
    public Object list(@RequestParam Integer shId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(oaApplyService.getEnableTemplate(shId, principal));
    }

    @GetMapping("/getLastApply")
    @Operation(summary = "获取最后一次申请详情")
    public Object getLastApply(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam Long templateId) {
        XhyOaApplyVo record = oaApplyService.getLastApply(shId, userId, templateId);
        return ResponseUtil.ok(record);
    }

    @GetMapping("/applyDetail")
    @Operation(summary = "表单详情")
    public Object applyDetail(@RequestParam Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(oaApplyService.applyDetail(shId, id));
    }

    @PostMapping("/submit")
    @Operation(summary = "表单提交")
    @Idempotent
    public Object submit(@RequestBody @Validated ProcessFormSubmitVo processFormSubmitVo) {
        oaApplyService.submit(processFormSubmitVo);
        return ResponseUtil.ok();
    }

    @PostMapping("/reSubmit")
    @Operation(summary = "表单重新提交")
    @Idempotent
    public Object reSubmit(@RequestBody @Validated ProcessFormSubmitVo processFormSubmitVo) {
        oaApplyService.reSubmit(processFormSubmitVo);
        return ResponseUtil.ok();
    }

    @PostMapping("/cancel")
    @Operation(summary = "表单撤销")
    public Object cancel(@RequestParam Long formApplyId, @RequestUser Long userId) {
        oaApplyService.cancel(formApplyId, userId);
        return ResponseUtil.ok();
    }
}
