package com.shy.minaAdmin.controller;

import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.dto.ApplyUserDto;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.annotation.Idempotent;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MemberApplyAuditDto;
import com.shy.db.service.UserApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/17
 */
@RestController
@RequestMapping("minaAdmin/userApply")
@Tag(name= "会员审核api")
@ApiDeprecated(version = "5.0")
public class MinaUserApplyController {

    @Autowired
    private UserApplyService userApplyService;

    @PostMapping("audit")
    @AdminOperateLog(AdminOperateEnum.AUDIT_CHAMBER_APPLY)
    @Idempotent
    @Operation(summary = "入会/入驻审核通过")
    public Object audit(@RequestShId Integer shId, @OperateLogParam @RequestBody MemberApplyAuditDto applyDto, @RequestUser Long userId) throws IllegalAccessException {
        userApplyService.audit(applyDto, userId, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("/list")
    @Operation(summary = "申请列表")
    public Object getList(ApplyUserDto applyUserDto, @RequestUser Long userId) {
        Map<String, Object> map = userApplyService.getList(applyUserDto, userId);
        return ResponseUtil.ok(map);
    }


    @GetMapping("/{id}/detail")
    @Operation(summary = "申请详情")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestParam Integer shId) {
        return ResponseUtil.ok();
    }

}
