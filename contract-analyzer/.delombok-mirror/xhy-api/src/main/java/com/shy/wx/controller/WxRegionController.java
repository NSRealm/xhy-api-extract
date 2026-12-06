package com.shy.wx.controller;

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
@RequestMapping("/${minaCp.name}/wx/region")
public class WxRegionController {

    private final RegionService regionService;

    public WxRegionController(RegionService regionService) {
        this.regionService = regionService;
    }

    @GetMapping("/getRegionList")
    @Operation(summary="获取省市区列表")
    public Object getRegionList( @RequestParam String regionCode) {
        List<RegionInfo> list = regionService.getRegionList(regionCode);
        return ResponseUtil.ok(list);
    }

}
