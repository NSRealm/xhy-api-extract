package com.shy.wx.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.CertAuditService;
import com.shy.db.service.CertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("${minaCp.name}/wx/certAudit")
@Tag(name= "证书审批api")
public class WxCertAuditController {

    @Resource
    private CertAuditService certAuditService;
    @Resource
    private CertService certService;

    @GetMapping("list")
    @Operation(summary = "获取用户可上传编辑的证书列表",parameters = {
            @Parameter(name = "certType", description = "证书类型，1企业证书 2人员证书"),
            @Parameter(name = "auditType", description = "1 添加证书  2 编辑证书"),
    })
    public Object list(@RequestParam Integer shId, Integer auditType,Integer certType,
                       @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        return ResponseUtil.ok(certAuditService.getList(shId, auditType, certType, page, limit));
    }

    @GetMapping("certFields")
    @Operation(summary = "获取证书字段", parameters = {
            @Parameter(name = "type", description = "1 添加证书  2 编辑证书")
    })
    public Object certFields(@RequestParam Integer shId, @RequestParam Integer certId, @RequestParam Integer type, Long mcId) {
        return ResponseUtil.ok(certService.getCertAuditFields(shId, certId, type, mcId));
    }

}
