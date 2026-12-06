package com.shy.mms.controller;

import com.shy.common.entity.RegionSelection;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.RegionService;
import com.shy.common.entity.RegionInfo;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/mms/region")
public class MmsRegionController {

    private final RegionService regionService;

    public MmsRegionController(RegionService regionService) {
        this.regionService = regionService;
    }

    @GetMapping("/getRegionList")
    @Operation(summary="获取省市区列表")
    public Object getRegionList( @RequestParam String regionCode) {
        List<RegionInfo> list = regionService.getRegionList(regionCode);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/allAreaMobileCode")
    @Operation(summary="获取国际区号列表")
    public Object getAllAreaMobileCode() {
        List<RegionSelection> list = regionService.getAllAreaCode();
        return ResponseUtil.ok(list);
    }

}
