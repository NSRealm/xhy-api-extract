package com.shy.admin.controller;

import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.CdnDomainService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/cdnDomain")
@Tag(name= "CDN域名api")
public class AdminCdnDomainController {
    @Autowired
    private CdnDomainService cdnDomainService;

    @GetMapping("/getAvailableDomain")
    @ApiDeprecated(version = "3.1.8")
    public Object getAvailableDomain() {
        return ResponseUtil.ok(cdnDomainService.getAvailableDomains(0));
    }
}
