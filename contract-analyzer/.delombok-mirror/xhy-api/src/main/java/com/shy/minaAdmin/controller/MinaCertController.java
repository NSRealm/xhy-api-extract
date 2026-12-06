package com.shy.minaAdmin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.AuditDto;
import com.shy.db.service.CertService;

import com.shy.db.service.ProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author lxl
 * @Description 移動管理端證書api
 * @createTime 2023年08月22日 16:38:00
 *
 * <p>租户 id 统一取自登录令牌（{@link RequestShId}），不再接收前端 shId。
 */
@RestController
@RequestMapping("/minaAdmin/cert")
public class MinaCertController {

    @Autowired
    private CertService certService;
    @Autowired
    private ProcessService processService;

    @GetMapping("auditList")
    @Operation(summary = "证书审核列表")
    public Object auditList(@RequestShId Integer shId, Integer certType, @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size, Integer auditStatus, String searchText) {
        Map<String, Object> map = certService.getAuditList(shId, certType, page, size, auditStatus, searchText);
        return ResponseUtil.ok(map);
    }

    @PostMapping("certAudit")
    @Operation(summary = "审核证书",parameters = {
            @Parameter(name = "processId", description = "流程实例id"),
            @Parameter(name = "auditStatus", description = "审核结果 -1拒绝 1通过"),
            @Parameter(name = "curNodeId", description = "页面打开时的流程节点id，可选；传了会校验流程是否已被推进")
    })
    @Idempotent
    public Object certAudit(@RequestParam Long processId, @RequestParam Integer auditStatus, String remark,
                            @RequestParam(required = false) Long curNodeId, @RequestUser Long userId,
                            @RequestShId Integer shId) {
        ProcessAuditDto auditDto = new ProcessAuditDto(processId, userId, auditStatus, remark);
        // 页面打开时的流程节点：传了才校验，防止停留页面把流程又推进一个节点
        auditDto.setCurNodeId(curNodeId);
        auditDto.setShId(shId);
        processService.audit(auditDto);
        return ResponseUtil.ok();
    }

    @GetMapping("auditDetail")
    @Operation(summary = "证书审核详情")
    public Object auditDetail(@RequestParam Long changeId, @RequestShId Integer shId) {
        Map<String, Object> auditDetail = certService.getAuditDetail(changeId, shId);
        return ResponseUtil.ok(auditDetail);
    }
}
