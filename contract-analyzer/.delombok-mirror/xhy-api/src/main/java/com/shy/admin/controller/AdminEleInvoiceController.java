package com.shy.admin.controller;

import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.eleInvoice.dto.*;
import com.shy.db.eleInvoice.dto.AppIdVo;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveVo;
import com.shy.db.eleInvoice.context.EleInvoiceHandlerContext;
import com.shy.db.service.CompanyBusinessQueryService;
import com.shy.db.service.EleInvoiceService;
import com.shy.db.service.PayNotifyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/admin/eleInvoice")
@Tag(name = "自动开票api")
public class AdminEleInvoiceController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminEleInvoiceController.class);
    @Autowired
    private EleInvoiceHandlerContext invoiceHandlerContext;
    @Autowired
    private EleInvoiceService eleInvoiceService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private CompanyBusinessQueryService companyBusinessQueryService;

    @GetMapping("eleInvoiceInfo")
    @Operation(summary = "获取自动开票配置")
    public Object eleInvoiceInfo(@RequestShId Integer shId) {
        return ResponseUtil.ok(eleInvoiceService.getByShId(shId));
    }

    @GetMapping("getRedirectUrl")
    @Operation(summary = "获取跳转地址")
    public Object getRedirectUrl(@RequestShId Integer shId) {
        String url = invoiceHandlerContext.getHandler(shId).getRedirectUrl(shId);
        return ResponseUtil.ok(url);
    }

    @GetMapping("callBack")
    @Operation(summary = "授权回调", parameters = {@Parameter(name = "code", description = "解析回调页获取，用于换取访问令牌"), @Parameter(name = "stat", description = "自定义参数，实际为shId"), @Parameter(name = "taxnum", description = "解析回调页获取")})
    public Object callBack(Integer state, String code, String taxnum) {
        log.error("授权回调,state:{},code:{},taxnum:{}", state, code, taxnum);
        if (state == null) {
            return ResponseUtil.badArgumentValue();
        }
        invoiceHandlerContext.getHandler(state).callBack(state, code, taxnum);
        return ResponseUtil.ok();
    }

    @PostMapping("submitInvoice")
    @Operation(summary = "提交开票信息")
    @Idempotent
    public Object submitInvoice(@RequestShId Integer shId, @RequestBody ArInvoicePreReceiveVo invoicePreReceive) {
        // 开票主体以登录租户为准，忽略请求体传入的 shId
        invoicePreReceive.setShId(shId);
        companyBusinessQueryService.checkInvoiceHeader(invoicePreReceive.getShId(), invoicePreReceive.getArInvoice().getBuyerName(), invoicePreReceive.getArInvoice().getBuyerTaxno());
        invoiceHandlerContext.getHandler(invoicePreReceive.getShId()).commitData(invoicePreReceive.getShId(), invoicePreReceive.getArInvoice());
        return ResponseUtil.ok();
    }

    @GetMapping("getInvoiceImage")
    @Operation(summary = "获取发票图片")
    public Object previewInvoiceImage(@RequestShId Integer shId, @RequestParam String billNumber) {
        String image = invoiceHandlerContext.getHandler(shId).preview(shId, billNumber);
        return ResponseUtil.ok(image);
    }

    @PostMapping("invoiceConfirm")
    @Operation(summary = "确认开票")
    @Idempotent
    public Object invoiceConfirm(@RequestShId Integer shId, @RequestParam String billNumber, @RequestParam String appid, @RequestParam Integer invoiceTo, @RequestUser Long optUserId) {
        String fileName = payNotifyService.invoiceConfirm(shId, billNumber, appid, invoiceTo, optUserId);
        return ResponseUtil.ok(fileName);
    }

    @PostMapping("redPunch")
    @AdminOperateLog(AdminOperateEnum.SERVICE_ORDER_RED_PUNCH)
    @Operation(summary = "发票红冲")
    @Idempotent
    public Object redPunch(@RequestShId Integer shId, @OperateLogParam @RequestParam Integer notifyId, @RequestParam(required = false) String appId, @RequestUser Long optUserId) {
        payNotifyService.redPunch(shId, notifyId, optUserId, appId);
        return ResponseUtil.ok();
    }

    @GetMapping("getInvoiceType")
    @Operation(summary = "获取发票类型")
    public Object getInvoiceType(@RequestParam String plx, @RequestShId Integer shId) {
        List<InvoiceTypeDto> invoiceType = invoiceHandlerContext.getHandler(shId).getInvoiceType(plx);
        return ResponseUtil.ok(invoiceType);
    }

    @GetMapping("getAppIdList")
    @Operation(summary = "获取appid列表")
    public Object getAppIdList(@RequestShId Integer shId, @RequestParam(defaultValue = "false") Boolean refresh, @RequestUser Long userId) {
        List<AppIdVo> appIdList = invoiceHandlerContext.getHandler(shId).getAppIdList(shId, refresh, userId);
        return ResponseUtil.ok(appIdList);
    }

    @GetMapping("getProductCodeTree")
    @Operation(summary = "获取商品编码")
    public Object getProductCodeTree(@RequestShId Integer shId) {
        Object productCodeTree = invoiceHandlerContext.getHandler(shId).getProductCodeTree(shId);
        return ResponseUtil.ok(productCodeTree);
    }
}
