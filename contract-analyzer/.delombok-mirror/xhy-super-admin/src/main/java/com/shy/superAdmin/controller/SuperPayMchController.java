package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.TkPayMch;
import com.shy.db.entity.ZpCorporateAccount;
import com.shy.db.service.PayMchService;
import com.shy.db.vo.MallBookPayMchVo;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author lxl
 * @Description 支付账户api
 * @createTime 2024年08月14日 16:35:00
 */
@RestController
@RequestMapping("/superAdmin/payMch")
public class SuperPayMchController {

    @Autowired
    private PayMchService payMchService;

    @GetMapping("payInfo")
    @Operation(summary = "获取微信支付账号列表，不含分账子账号")
    public Object payInfo(@RequestParam Integer shId) {
        List<TkPayMch> mchList = payMchService.getByShId(shId);
        return ResponseUtil.ok(mchList);
    }

    @PostMapping("addPayInfo")
    @Operation(summary = "添加微信支付账户")
    public Object addPayInfo(@RequestBody @Validated(Valid.Create.class) TkPayMch payMch) {
        payMchService.addPayInfo(payMch);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePayInfo")
    @Operation(summary = "修改微信支付账户")
    public Object updatePayInfo(@RequestBody @Validated(Valid.Update.class) TkPayMch payMch) {
        payMchService.updatePayInfo(payMch);
        return ResponseUtil.ok();
    }

    @PostMapping("deletePayInfo")
    @Operation(summary = "删除微信支付账户")
    public Object deletePayInfo(@RequestParam Integer id) {
        payMchService.delete(id);
        return ResponseUtil.ok();
    }


    @GetMapping("getMBPayInfo")
    @Operation(summary = "获取mb分账账户")
    public Object getMbPayInfo(@RequestParam Integer shId) {
        MallBookPayMchVo mchVo = payMchService.getMBPayInfo(shId);
        return ResponseUtil.ok(mchVo);
    }

    @GetMapping("getCorporateAccount")
    @Operation(summary = "获取对公转账账户")
    public Object getCorporateAccount(@RequestParam Integer shId) {
        List<ZpCorporateAccount> corporateAccount = payMchService.getCorporateAccount(shId);
        return ResponseUtil.ok(corporateAccount);
    }

    @PostMapping("saveCorporateAccount")
    @Operation(summary = "保存对公转账账户")
    public Object saveCorporateAccount(@Validated @RequestBody List<ZpCorporateAccount> accounts) {
        payMchService.saveCorporateAccount(accounts);
        return ResponseUtil.ok();
    }

}
