package com.shy.wx.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.eleInvoice.dto.pst.LoginTaxBureauParam;
import com.shy.db.service.InvoiceAgencyService;
import com.shy.db.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author lxl
 * @Description 劳务发票代开接口
 * @createTime 2025年12月15日 12:06:00
 */
@RestController
@RequestMapping("${minaCp.name}/wx/invoiceAgent")
@Tag(name = "劳务发票代开接口")
public class WxInvoiceAgentController {

    @Autowired
    private InvoiceAgencyService invoiceAgencyService;
    @Autowired
    private UserService userService;

    @GetMapping("personInfo")
    @Operation(summary="获取登录人信息")
    @DesensitizationData
    public Object personInfo(@RequestUser Long userId) {
        return ResponseUtil.ok(userService.getById(userId));
    }

    @GetMapping("feeList")
    @Operation(summary="代开费用列表")
    public Object feeList(@RequestUser Long userId,
                          @RequestParam(required = false) Long invoiceAgencyId,
                          @RequestParam Integer page,
                          @RequestParam Integer size) {
        Map<String, Object> map = invoiceAgencyService.getFeeListByUserId(userId, invoiceAgencyId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("loginTaxBureau")
    @Operation(summary="登录电子税务局,返回code为SMS,表示需要填写验证码")
    public Object loginTaxBureau(@RequestBody LoginTaxBureauParam param, @RequestUser Long userId) throws Exception {
        param.setUserId(userId);
        String code = invoiceAgencyService.loginTaxBureau(param);
        return ResponseUtil.ok(code);
    }

    @PostMapping("commitSmsCode")
    @Operation(summary="提交税局验证码")
    public Object commitSmsCode(@RequestUser Long userId, @RequestParam String smsCode) {
        invoiceAgencyService.commitSmsCode(userId, smsCode);
        return ResponseUtil.ok();
    }

    @PostMapping("syncInvoiceStatus")
    @Operation(summary="刷新开票状态")
    public Object syncInvoiceStatus(@RequestUser Long userId) {
        invoiceAgencyService.syncInvoiceStatusFromHistoryQuery(userId);
        return ResponseUtil.ok();
    }

    @GetMapping("getAgencyDetail")
    @Operation(summary="获取代开申请单明细")
    public Object feeDetail(@RequestParam Long id, @RequestUser Long userId) throws Exception {
        invoiceAgencyService.assertOwnedByUser(id, userId);
        return ResponseUtil.ok(invoiceAgencyService.getAgencyDetail(id));
    }

    @PostMapping("applyAgency")
    @Operation(summary = "提交代开申请单")
    public Object applyAgency(@RequestParam Long id, String note, @RequestUser Long userId) throws Exception {
        invoiceAgencyService.assertOwnedByUser(id, userId);
        return ResponseUtil.ok(invoiceAgencyService.applyAgency(id, note));
    }

    @PostMapping("confirmAgency")
    @Operation(summary = "确认代开申请")
    public Object confirmInvoice(@RequestParam Long id, @RequestUser Long userId) throws Exception {
        invoiceAgencyService.assertOwnedByUser(id, userId);
        return ResponseUtil.ok(invoiceAgencyService.confirmInvoice(id));
    }

    @GetMapping("getCurrentLoginLevel")
    @Operation(summary = "获取当前登录等级")
    public Object getCurrentLoginLevel(@RequestParam Long id, @RequestUser Long userId) throws Exception {
        invoiceAgencyService.assertOwnedByUser(id, userId);
        return ResponseUtil.ok(invoiceAgencyService.getCurrentLoginLevel(id));
    }

    @PostMapping("createFaceAuthQrCode")
    @Operation(summary = "获取人脸识别二维码")
    public Object createFaceAuthQrCode(@RequestParam Long id, @RequestUser Long userId) throws Exception {
        invoiceAgencyService.assertOwnedByUser(id, userId);
        return ResponseUtil.ok(invoiceAgencyService.createFaceAuthQrCode(id));
    }

    @GetMapping("verifyFaceAuthQrCode")
    @Operation(summary = "获取人脸识别结果")
    public Object verifyFaceAuthQrCode(@RequestParam Long id, @RequestParam String qrcodeId,
                                       @RequestUser Long userId) throws Exception {
        invoiceAgencyService.assertOwnedByUser(id, userId);
        return ResponseUtil.ok(invoiceAgencyService.verifyFaceAuthQrCode(id, qrcodeId));
    }

    @GetMapping("getPayCode")
    @Operation(summary="获取支付码")
    public Object getPayCode(@RequestParam Long id, @RequestUser Long userId) throws Exception {
        invoiceAgencyService.assertOwnedByUser(id, userId);
        return ResponseUtil.ok(invoiceAgencyService.getPayCode(id));
    }

    @GetMapping("getPayResult")
    @Operation(summary="获取支付结果")
    public Object getPayResult(@RequestParam Long id, @RequestUser Long userId) throws Exception {
        invoiceAgencyService.assertOwnedByUser(id, userId);
        return ResponseUtil.ok(invoiceAgencyService.getPayResult(id));
    }

    @PostMapping("agencyInvoice")
    @Operation(summary = "开具代开发票")
    public Object agencyInvoice(@RequestParam Long id, @RequestUser Long userId) throws Exception {
        invoiceAgencyService.assertOwnedByUser(id, userId);
        return ResponseUtil.ok(invoiceAgencyService.agencyInvoice(id));
    }


}
