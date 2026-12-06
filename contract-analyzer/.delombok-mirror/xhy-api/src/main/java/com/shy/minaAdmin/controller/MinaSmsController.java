package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpWxMpAuthorize;
import com.shy.db.service.WxOpenFansService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("minaAdmin/sms")
public class MinaSmsController {

    @Autowired
    private WxOpenFansService openFansService;

    @GetMapping("getMpInfo")
    public Object getMpInfo(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<ZpWxMpAuthorize> mpInfo = openFansService.getMpInfo(shId, branchId);
        return ResponseUtil.ok(mpInfo);
    }


}
