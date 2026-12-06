package com.shy.pcWeb.controller;


import com.shy.common.util.ResponseUtil;
import com.shy.db.service.PeriodicalListService;
import com.shy.pcWeb.config.anno.DomainMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 期刊
 */
@RestController
@RequestMapping("/pcWeb/periodicalList")
public class PcPeriodicalListController {

    @Resource
    private PeriodicalListService periodicalListService;

    @GetMapping("/getDetail")
    public Object getDetail(@DomainMapping Integer shIdMapping) {
        return ResponseUtil.ok(periodicalListService.getDetail(shIdMapping));
    }


}
