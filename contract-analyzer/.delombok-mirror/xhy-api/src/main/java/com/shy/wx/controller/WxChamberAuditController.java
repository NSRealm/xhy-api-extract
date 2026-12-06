package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.entity.ZpChamberAudit;
import com.shy.db.service.ChamberAuditService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商会入驻
 */

@RequestMapping("${minaCp.name}/wx/chamberAudit")
@Tag(name= "商会入驻")
@RestController
public class WxChamberAuditController {

    @Autowired
    private ChamberAuditService auditService;

    @PostMapping("createChamberAudit")
    @Operation(summary="提交审核")
    @Idempotent
    public Object createChamberAudit(@RequestBody ZpChamberAudit audit) {
        auditService.insertChamberAudit(audit);
        return ResponseUtil.ok();
    }

    @PostMapping("updateIntroductionById")
    @Operation(summary="商会信息编辑")
    public Object updateIntroductionById(@RequestBody TkChamberBranch chamberBranch) {
        auditService.updateIntroductionById(chamberBranch);
        return ResponseUtil.ok();
    }

    @GetMapping("detail")
    @Operation(summary="获取商会信息")
    public Object detail(Integer branchId) {
        return ResponseUtil.ok(auditService.detail(branchId));
    }

}
