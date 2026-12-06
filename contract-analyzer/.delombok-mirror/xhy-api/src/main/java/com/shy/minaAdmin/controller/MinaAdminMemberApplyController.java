package com.shy.minaAdmin.controller;

import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.dto.ApplyUserDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MemberApplyAuditDto;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.service.MemberApplyPayService;
import com.shy.db.service.UserApplyExportService;
import com.shy.db.service.UserApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/minaAdmin/apply_user")
@Tag(name= "入会申请管理")
public class MinaAdminMemberApplyController {

    @Resource
    private UserApplyService userApplyService;
    // 导出直调导出服务（不再经 UserApplyService 的转发门面，#4049 环6）
    @Resource
    private UserApplyExportService userApplyExportService;
    @Resource
    private MemberApplyPayService memberApplyPayService;

    @GetMapping("/list")
    public Object getList(ApplyUserDto applyUserDto, @RequestUser Long userId) {
        Map<String, Object> map = userApplyService.getList(applyUserDto, userId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/export")
    public Object export(ApplyUserDto applyUserDto) {
        return ResponseUtil.ok(userApplyExportService.export(applyUserDto));
    }

    @PostMapping("updateMemberApplyFieldAnswer")
    @Operation(summary="编辑入会申请业务字段答案")
    @Idempotent
    public Object updateMemberApplyFieldAnswer(@RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        userApplyService.updateMemberApplyFieldAnswer(fieldAnswer);
        return ResponseUtil.ok();
    }

    @PostMapping("audit")
    @AdminOperateLog(AdminOperateEnum.AUDIT_CHAMBER_APPLY)
    @Idempotent
    @Operation(summary = "入会/入驻审核通过")
    public Object audit(@RequestShId Integer shId, @OperateLogParam @RequestBody MemberApplyAuditDto applyDto, @RequestUser Long userId) throws IllegalAccessException {
        userApplyService.audit(applyDto, userId, shId);
        return ResponseUtil.ok();
    }

    /**
     * 根据用户入会申请表记录的 id 修改审核状态为已关闭
     *
     * @param id   申请表记录的 id
     * @param shId 商会id
     */
    @Operation(summary = "根据用户入会申请表记录的 id 修改审核状态为已关闭")
    @GetMapping("/{id}/closeApply")
    public Object closeApply(@PathVariable Long id, Integer shId) {
        if (shId == null || id == null) {
            return ResponseUtil.badArgument();
        }

        userApplyService.closeApply(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateShareUser")
    @Operation(summary = "修改渠道来源")
    public Object updateShareUser(@RequestParam Long memberApplyId,@RequestParam Long shareUserId){
        userApplyService.updateShareUser(memberApplyId, shareUserId);
        return ResponseUtil.ok();
    }

    @PostMapping("payByAdmin")
    @Operation(summary = "秘书处代支付")
    @Idempotent
    public Object payByAdmin(@RequestParam Long applyId, String payTicket){
        XhyMemberApply memberApply = userApplyService.getById(applyId);
        memberApplyPayService.payMemberApplyByAdmin(memberApply, payTicket);
        return ResponseUtil.ok();
    }

}
