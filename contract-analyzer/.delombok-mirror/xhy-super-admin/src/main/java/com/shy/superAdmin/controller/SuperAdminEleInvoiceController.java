package com.shy.superAdmin.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.eleInvoice.context.EleInvoiceHandlerContext;
import com.shy.db.eleInvoice.dto.AppIdVo;
import com.shy.db.eleInvoice.dto.InvoiceTypeDto;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveVo;
import com.shy.db.entity.XhyChamberOrder;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.enums.XhyCompanyEnum;
import com.shy.db.service.EleInvoiceService;
import com.shy.db.service.OrderService;
import com.shy.superAdmin.service.SuperChamberPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/superAdmin/eleInvoice")
@Tag(name = "超管自动开票api")
public class SuperAdminEleInvoiceController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperAdminEleInvoiceController.class);
    @Autowired
    private EleInvoiceHandlerContext invoiceHandlerContext;
    @Autowired
    private EleInvoiceService eleInvoiceService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private SuperChamberPaymentService paymentService;

    @GetMapping("eleInvoiceInfo")
    @Operation(summary = "获取自动开票配置")
    public Object eleInvoiceInfo(@RequestParam Integer shId) {
        return ResponseUtil.ok(eleInvoiceService.getByShId(shId));
    }

    @GetMapping("/autoInvoiceData")
    @Operation(summary = "获取自动开票数据", parameters = {@Parameter(name = "orderId", description = "订单id", required = true), @Parameter(name = "shId", description = "开票主体id：上海公司0、武汉公司-1、成都公司-2", required = true)})
    public Object autoInvoiceData(@RequestParam Integer orderId, @RequestParam Integer shId) {
        ArInvoicePreReceiveDto invoiceData = orderService.autoInvoiceData(orderId, shId);
        return ResponseUtil.ok(invoiceData);
    }

    @GetMapping("getRedirectUrl")
    @Operation(summary = "获取跳转地址")
    public Object getRedirectUrl(@RequestParam Integer shId) {
        String url = invoiceHandlerContext.getHandler(shId).getRedirectUrl(shId);
        return ResponseUtil.ok(url);
    }

    @PostMapping("submitInvoice")
    @Operation(summary = "提交开票信息")
    public Object submitInvoice(@RequestBody ArInvoicePreReceiveVo invoicePreReceive) {
        //校验订单信息
        XhyChamberOrder order = orderService.getByPayNo(invoicePreReceive.getArInvoice().getBillNumber());
        AssertUtils.error(order == null, "订单信息不存在！");
        //上海、成都仅对公转账可选，武汉不限；按开票主体 id 判断。
        //不再用 sellerName 反查枚举：tax_name 是税务登记全称，与枚举名逐字相等的前提不可靠（成都接入时由此外漏）。
        Integer invoiceShId = invoicePreReceive.getShId();
        AssertUtils.error(XhyCompanyEnum.getById(invoiceShId) == null, "开票公司不存在，请检查提交信息！");
        boolean onlyOfflinePay = XhyCompanyEnum.SHANGHAI.getId().equals(invoiceShId) || XhyCompanyEnum.CHENGDU.getId().equals(invoiceShId);
        AssertUtils.error(!PayTypeEnum.OFFLINE_PAY.getPayType().equals(order.getPayType()) && onlyOfflinePay, "开票公司与订单类型不匹配，请检查提交信息！");
        // 财务编辑后的金额由服务层核对；通过后再调用三方，不持有写事务。
        orderService.checkInvoiceAmounts(invoiceShId, invoicePreReceive.getArInvoice());
        //调三方接口预提交开票信息
        invoiceHandlerContext.getHandler(invoiceShId).commitData(invoiceShId, invoicePreReceive.getArInvoice());
        return ResponseUtil.ok();
    }

    @GetMapping("getInvoiceImage")
    @Operation(summary = "获取发票图片")
    public Object previewInvoiceImage(@RequestParam Integer shId, @RequestParam String billNumber) {
        String image = invoiceHandlerContext.getHandler(shId).preview(shId, billNumber);
        return ResponseUtil.ok(image);
    }

    @PostMapping("invoiceConfirm")
    @Operation(summary = "确认开票")
    public Object invoiceConfirm(@RequestParam Integer shId, @RequestParam String billNumber, @RequestParam String appid, @RequestParam Integer invoiceTo, @RequestUser Long optUserId) {
        String fileName = paymentService.invoiceConfirm(shId, billNumber, appid, invoiceTo, optUserId);
        return ResponseUtil.ok(fileName);
    }

    @GetMapping("getInvoiceType")
    @Operation(summary = "获取发票类型")
    public Object getInvoiceType(@RequestParam String plx, @RequestParam Integer shId) {
        List<InvoiceTypeDto> invoiceType = invoiceHandlerContext.getHandler(shId).getInvoiceType(plx);
        return ResponseUtil.ok(invoiceType);
    }

    @GetMapping("getCompanyType")
    @Operation(summary = "获取协会易可选开票公司")
    public Object getCompanyType() {
        return ResponseUtil.ok(XhyCompanyEnum.values());
    }

    @PostMapping("/saveInvoiceInfo")
    @Operation(summary = "保存发票信息")
    public Object saveInvoiceInfo(@RequestBody ZpInvoiceRecord record) {
        paymentService.saveInvoiceInfo(record);
        return ResponseUtil.ok();
    }

    @GetMapping("getAppIdList")
    @Operation(summary = "获取appid列表")
    public Object getAppIdList(@RequestParam Integer shId, @RequestUser Long userId) {
        List<AppIdVo> appIdList = invoiceHandlerContext.getHandler(shId).getAppIdList(shId, true, userId);
        return ResponseUtil.ok(appIdList);
    }

    @GetMapping("getProductCodeTree")
    @Operation(summary = "获取商品编码")
    public Object getProductCodeTree(@RequestParam Integer shId) {
        Object productCodeTree = invoiceHandlerContext.getHandler(shId).getProductCodeTree(shId);
        return ResponseUtil.ok(productCodeTree);
    }

    @GetMapping("/getLastInvoiceInfo")
    @Operation(summary = "获取最新开票信息")
    public Object getLastInvoiceInfo(@RequestParam Integer shId) {
        ZpInvoiceRecord lastInvoiceInfo = orderService.getLastInvoiceInfo(shId);
        return ResponseUtil.ok(lastInvoiceInfo);
    }
}
