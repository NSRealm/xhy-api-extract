package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.CdnFlowStatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 超管协会流量。月统计和资源明细转发已有流量服务，算法与 console 相同。
 */
@RestController
@RequestMapping("/superAdmin/chamber/flow")
@Tag(name = "协会流量")
public class SuperChamberFlowController {

    @Resource
    private CdnFlowStatService cdnFlowStatService;

    @GetMapping("recentYear")
    @Operation(summary = "从上一个归零日到现在的流量汇总")
    public Object recentYear(@RequestParam Integer id) {
        return ResponseUtil.ok(cdnFlowStatService.getRecentYearFlow(id));
    }

    @GetMapping("stat")
    @Operation(summary = "流量月统计")
    public Object stat(@RequestParam Integer shId, @RequestParam String startTime, @RequestParam String endTime) {
        return ResponseUtil.ok(cdnFlowStatService.statShFlowsByShId(shId, startTime, endTime));
    }

    @GetMapping("detail")
    @Operation(summary = "流量资源明细")
    public Object detail(@RequestParam Integer shId, @RequestParam String startTime, @RequestParam String endTime,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(cdnFlowStatService.getShFlowsByShId(shId, startTime, endTime, page, size));
    }
}
