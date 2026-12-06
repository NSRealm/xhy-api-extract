package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.CompanyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/company/")
@Tag(name = "单位api")
public class AdminCompanyController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminCompanyController.class);
    @Autowired
    private CompanyService companyService;

    @GetMapping("list")
    public Object list(@RequestShId Integer shId, @RequestParam String companyName) {
        return ResponseUtil.ok(companyService.getByCompanyName(shId, companyName));
    }
}
