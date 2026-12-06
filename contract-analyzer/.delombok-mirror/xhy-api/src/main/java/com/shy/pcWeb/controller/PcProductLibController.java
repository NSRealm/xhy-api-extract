package com.shy.pcWeb.controller;

import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ProductLibSearchDto;
import com.shy.db.service.ProductLibService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 官网产品库：名录、详情、筛选配置。
 * 只返回审核通过且已上线的产品；联络人/联系方式/申请附件等不对外字段由 Service 剔除。
 */
@RestController
@RequestMapping("/pcWeb/productLib")
@Tag(name = "官网产品库api")
public class PcProductLibController {

    @Autowired
    private ProductLibService productLibService;

    @PostMapping("list")
    @Operation(summary = "产品名录")
    public Object list(@DomainMapping Integer mappingShId, @RequestBody ProductLibSearchDto searchDto) {
        return ResponseUtil.ok(productLibService.getPublicPage(mappingShId, searchDto));
    }

    @GetMapping("detail")
    @Operation(summary = "产品详情（浏览数 +1）")
    public Object detail(@DomainMapping Integer mappingShId, @RequestParam Long id) {
        return ResponseUtil.ok(productLibService.getPublicDetail(mappingShId, id));
    }

    @GetMapping("filters")
    @Operation(summary = "筛选区配置（字段与选项）")
    public Object filters(@DomainMapping Integer mappingShId) {
        return ResponseUtil.ok(productLibService.getPublicFilters(mappingShId));
    }
}
