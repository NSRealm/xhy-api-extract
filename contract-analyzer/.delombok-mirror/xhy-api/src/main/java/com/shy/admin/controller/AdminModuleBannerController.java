package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.ZpModuleBanner;
import com.shy.db.service.ModuleBannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/2/23
 */
@RestController
@RequestMapping("/admin/banner")
public class AdminModuleBannerController {

    @Autowired
    private ModuleBannerService moduleBannerService;

    @PostMapping("/create")
    public Object create(@RequestBody @Validated ZpModuleBanner banner) {
        moduleBannerService.insertBanner(banner);
        return ResponseUtil.ok();
    }

    @GetMapping("list")
    public Object list(@RequestShId Integer shId, @RequestParam Short moduleType, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size, Boolean online) {
        Map<String, Object> bannerList = moduleBannerService.getBannerList(shId, moduleType, online, page, size);
        return ResponseUtil.ok(bannerList);
    }

    @PostMapping("update")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpModuleBanner banner) {
        moduleBannerService.updateBanner(banner);
        return ResponseUtil.ok();
    }

    @PostMapping("online")
    public Object online(@RequestParam Integer id, @RequestParam Boolean online, @RequestShId Integer shId) {
        moduleBannerService.online(id, online, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    public Object delete(@RequestParam Integer id, @RequestShId Integer shId) {
        moduleBannerService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    public Object move(@RequestParam Integer id, @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        moduleBannerService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }
}
