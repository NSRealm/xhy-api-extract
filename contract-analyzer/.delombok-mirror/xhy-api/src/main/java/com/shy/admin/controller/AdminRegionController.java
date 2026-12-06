package com.shy.admin.controller;

import com.shy.common.entity.RegionSelection;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpRegionSelection;
import com.shy.db.service.RegionService;
import com.shy.common.entity.RegionInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/1
 */
@RestController
@RequestMapping("/admin/region")
public class AdminRegionController {

    @Autowired
    private RegionService regionService;

    @GetMapping("regionList")
    public Object list() {
        List<RegionInfo> list = regionService.getList();
        return ResponseUtil.ok(list);
    }

    @GetMapping("getChildren")
    public Object list(@RequestParam Integer parentId) {
        List<RegionInfo> list = regionService.getChildren(parentId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("allAreaMobileCode")
    public Object getAllAreaCode() {
        List<RegionSelection> allAreaCode = regionService.getAllAreaCode();
        return ResponseUtil.ok(allAreaCode);
    }

}
