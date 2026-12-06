package com.shy.wx.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ModuleBannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/2/24
 */
@RequestMapping("${minaCp.name}/banner")
@RestController
public class WxModuleBannerController {

    @Autowired
    private ModuleBannerService moduleBannerService;

    @GetMapping("banners")
    public Object banners(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Short moduleType,
                          @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> bannerList = moduleBannerService.getBannerList(shId, moduleType, true, page, size);
        return ResponseUtil.ok(bannerList);
    }
}
