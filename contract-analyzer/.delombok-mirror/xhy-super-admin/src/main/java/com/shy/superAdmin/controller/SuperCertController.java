package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpCert;
import com.shy.common.util.Valid;
import com.shy.db.service.CertService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author lxl
 * @createTime 2023年02月24日 09:48:00
 */
@RestController
@RequestMapping("/superAdmin/cert")
@Tag(name= "超管证书api")
public class SuperCertController {

    @Autowired
    private CertService certService;

    @Operation(summary = "证书列表")
    @GetMapping("certList")
    public Object certList(@RequestParam Integer shId, Integer type,String keyword) {
        List<ZpCert> cert = certService.getCertByShId(shId, type, keyword);
        return ResponseUtil.ok(cert);
    }

    @Operation(summary = "创建证书模板")
    @PostMapping("createCert")
    public Object createCert(@RequestBody @Validated(Valid.Create.class) ZpCert cert) {
        certService.insertCert(cert);
        return ResponseUtil.ok();
    }

}
