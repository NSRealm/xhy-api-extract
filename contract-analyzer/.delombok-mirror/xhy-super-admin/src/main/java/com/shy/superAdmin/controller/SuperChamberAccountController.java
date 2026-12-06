package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpChamberAccountInfo;
import com.shy.db.service.ChamberAccountInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/11
 */
@RestController
@RequestMapping("/superAdmin/account")
public class SuperChamberAccountController {

    @Autowired
    private ChamberAccountInfoService chamberAccountInfoService;

    @GetMapping("detail")
    public Object detail(@RequestParam Integer shId, @RequestParam Integer type) {
        return ResponseUtil.ok(chamberAccountInfoService.getDetail(shId, type));
    }

    @PostMapping("create")
    public Object create(@RequestBody ZpChamberAccountInfo accountInfo) {
        ZpChamberAccountInfo detail = chamberAccountInfoService.getDetail(accountInfo.getShId(), accountInfo.getType());
        if (detail != null) {
            return ResponseUtil.fail(456, "信息已存在，请勿重复添加！");
        }
        chamberAccountInfoService.insert(accountInfo);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    public Object update(@RequestBody ZpChamberAccountInfo accountInfo) {
        if (accountInfo.getId() == null) {
            return ResponseUtil.badArgumentValue();
        }
        chamberAccountInfoService.update(accountInfo);
        return ResponseUtil.ok();
    }
}
