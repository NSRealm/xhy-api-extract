package com.shy.admin.controller;

import cn.hutool.core.exceptions.ValidateException;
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
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/apply_user")
@Tag(name= "入会申请管理")
public class AdminMemberApplyController {

    @Resource
    private UserApplyService userApplyService;
    // 导出直调导出服务（不再经 UserApplyService 的转发门面，断开 UserApplyService ⇄ UserApplyExportService 环，#4049 环6）
    @Resource
    private UserApplyExportService userApplyExportService;
    @Resource
    private MemberApplyPayService memberApplyPayService;

    @GetMapping("/list")
    public Object getList(ApplyUserDto applyUserDto, @RequestShId Integer shId, @RequestUser Long userId) {
        applyUserDto.setShId(shId);
        Map<String, Object> map = userApplyService.getList(applyUserDto, userId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/export")
    public Object export(ApplyUserDto applyUserDto, @RequestShId Integer shId) {
        applyUserDto.setShId(shId);
        return ResponseUtil.ok(userApplyExportService.export(applyUserDto));
    }

    @PostMapping("updateMemberApplyFieldAnswer")
    @Operation(summary="编辑入会申请业务字段答案")
    @Idempotent
    public Object updateMemberApplyFieldAnswer(@RequestShId Integer shId, @RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        userApplyService.updateMemberApplyFieldAnswer(fieldAnswer, shId);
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
    public Object closeApply(@PathVariable(value = "id")  Long id, @RequestShId Integer shId) {
        userApplyService.closeApply(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateShareUser")
    @Operation(summary = "修改渠道来源")
    public Object updateShareUser(@RequestShId Integer shId, @RequestParam Long memberApplyId,@RequestParam Long shareUserId){
        userApplyService.updateShareUser(memberApplyId, shareUserId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("payByAdmin")
    @Operation(summary = "秘书处代支付")
    @Idempotent
    public Object payByAdmin(@RequestShId Integer shId, @RequestParam Long applyId, String payTicket){
        XhyMemberApply memberApply = userApplyService.getByIdAndShId(applyId, shId);
        if (memberApply == null) {
            throw new ValidateException("未找到申请信息！");
        }
        memberApplyPayService.payMemberApplyByAdmin(memberApply, payTicket);
        return ResponseUtil.ok();
    }

    @PostMapping("batchResendPayNotice")
    @Operation(summary = "批量再次发送入会缴费通知")
    @Idempotent
    public Object batchResendPayNotice(@RequestShId Integer shId,
                                       @RequestParam List<Long> applyIds,
                                       @RequestUser Long userId) {
        userApplyService.batchResendPayNotice(shId, applyIds, userId);
        return ResponseUtil.ok();
    }

}
