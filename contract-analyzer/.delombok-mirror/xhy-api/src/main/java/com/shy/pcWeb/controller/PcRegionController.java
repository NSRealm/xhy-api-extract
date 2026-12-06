package com.shy.pcWeb.controller;

import com.shy.common.entity.RegionInfo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.RegionService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pcWeb/region")
public class PcRegionController {

    private final RegionService regionService;

    public PcRegionController(RegionService regionService) {
        this.regionService = regionService;
    }

    @GetMapping("/getRegionList")
    @Operation(summary="获取省市区列表")
    public Object getRegionList( @RequestParam String regionCode) {
        List<RegionInfo> list = regionService.getRegionList(regionCode);
        return ResponseUtil.ok(list);
    }

}
