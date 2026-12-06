package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyCertAudit;
import com.shy.db.service.CertAuditService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 证书审批接口：租户 id 统一取自登录令牌（{@link RequestShId}），不再接收前端 shId。
 */
@RestController
@RequestMapping("admin/certAudit")
@Tag(name= "证书审批api")
public class AdminCertAuditController {

    @Resource
    private CertAuditService certAuditService;

    @GetMapping("list")
    public Object list(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        return ResponseUtil.ok(certAuditService.getList(shId, null, null, page, limit));
    }

    @GetMapping("getByCertId")
    public Object getByCertId(@RequestShId Integer shId, @RequestParam Integer certId, @RequestParam Integer type) {
        return ResponseUtil.ok(certAuditService.getByCertId(shId, certId, type));
    }

    @PostMapping("create")
    public Object create(@RequestBody @Validated(Valid.Create.class) XhyCertAudit certAudit) {
        certAuditService.insertCertAudit(certAudit);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    public Object update(@RequestBody @Validated(Valid.Update.class) XhyCertAudit certAudit) {
        certAuditService.updateCertAudit(certAudit);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    public Object delete(@RequestParam Integer id) {
        certAuditService.deleteCertAudit(id);
        return ResponseUtil.ok();
    }


}
