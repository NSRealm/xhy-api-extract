package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.bo.LaborAgencyImportResult;
import com.shy.db.dto.LaborContractTemplateSaveDto;
import com.shy.db.entity.XhyInvoiceAgency;
import com.shy.db.entity.XhyInvoiceAgencySetting;
import com.shy.db.service.InvoiceAgencyService;
import com.shy.db.service.LaborContractTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController
@RequestMapping("/admin/invoiceAgency")
@Tag(name = "劳务代开api")
public class AdminInvoiceAgencyController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminInvoiceAgencyController.class);
    @Autowired
    private InvoiceAgencyService invoiceAgencyService;
    @Autowired
    private LaborContractTemplateService laborContractTemplateService;

    @GetMapping("existFeeName")
    @Operation(summary = "已有费用事项")
    public Object existFeeName(@RequestShId Integer shId, String keyword) {
        return ResponseUtil.ok(invoiceAgencyService.existFeeName(shId, keyword));
    }

    @GetMapping("feeList")
    @Operation(summary = "代开费用列表")
    public Object feeList(@RequestShId Integer shId, String keyword, @RequestParam Integer page, @RequestParam Integer size, @RequestParam boolean onlyLoggedIn) {
        return ResponseUtil.ok(invoiceAgencyService.getFeeListByShId(shId, keyword, page, size, onlyLoggedIn));
    }

    @PostMapping("syncTaxLoginStatus")
    @Operation(summary = "获取所有代开在税局的登录状态")
    public Object syncTaxLoginStatus(@RequestShId Integer shId) {
        invoiceAgencyService.syncTaxLoginStatus(shId);
        return ResponseUtil.ok();
    }

    @GetMapping("getAgencyInfo")
    @Operation(summary = "代开详情")
    public Object getAgencyInfo(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(invoiceAgencyService.getAgencyInfo(id, shId));
    }

    @PostMapping("syncInvoiceStatus")
    @Operation(summary = "刷新开票状态")
    public Object syncInvoiceStatus(@RequestShId Integer shId, @RequestParam Long userId) {
        invoiceAgencyService.syncInvoiceStatusFromHistoryQuery(userId, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("getAgencyDetail")
    @Operation(summary = "获取代开申请单明细")
    public Object feeDetail(@RequestShId Integer shId, @RequestParam Long id) throws Exception {
        return ResponseUtil.ok(invoiceAgencyService.getAgencyDetail(id, shId));
    }

    @PostMapping("applyAgency")
    @Operation(summary = "提交代开申请单")
    public Object applyAgency(@RequestShId Integer shId, @RequestParam Long id, String note) throws Exception {
        return ResponseUtil.ok(invoiceAgencyService.applyAgency(id, note, shId));
    }

    @PostMapping("confirmAgency")
    @Operation(summary = "确认代开申请")
    public Object confirmInvoice(@RequestShId Integer shId, @RequestParam Long id) throws Exception {
        return ResponseUtil.ok(invoiceAgencyService.confirmInvoice(id, shId));
    }

    @GetMapping("getPayCode")
    @Operation(summary = "获取支付码")
    public Object getPayCode(@RequestShId Integer shId, @RequestParam Long id) throws Exception {
        return ResponseUtil.ok(invoiceAgencyService.getPayCode(id, shId));
    }

    @GetMapping("getPayResult")
    @Operation(summary = "获取支付结果")
    public Object getPayResult(@RequestShId Integer shId, @RequestParam Long id) throws Exception {
        return ResponseUtil.ok(invoiceAgencyService.getPayResult(id, shId));
    }

    @PostMapping("agencyInvoice")
    @Operation(summary = "开具代开发票")
    public Object agencyInvoice(@RequestShId Integer shId, @RequestParam Long id) throws Exception {
        return ResponseUtil.ok(invoiceAgencyService.agencyInvoice(id, shId));
    }

    @GetMapping("getLoginStatus")
    @Operation(summary = "获取税局登录态")
    public Object getLoginStatus(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(invoiceAgencyService.getLoginStatus(id, shId));
    }

    @GetMapping("getAgencyInfoByUserId")
    @Operation(summary = "根据userId获取代开相关信息")
    public Object getAgencyInfoByUserId(@RequestShId Integer shId, @RequestParam Long userId) {
        return ResponseUtil.ok(invoiceAgencyService.getAgencyInfoByUserId(userId, shId));
    }

    @PostMapping("addFee")
    @Operation(summary = "添加代开费用")
    public Object addFee(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) XhyInvoiceAgency invoiceAgency) {
        invoiceAgency.setShId(shId);
        invoiceAgencyService.addFee(invoiceAgency);
        return ResponseUtil.ok();
    }

    @PostMapping("updateFee")
    @Operation(summary = "编辑代开费用")
    public Object updateFee(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) XhyInvoiceAgency invoiceAgency) {
        invoiceAgencyService.updateFee(invoiceAgency, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteFee")
    @Operation(summary = "删除代开费用")
    public Object deleteFee(@RequestShId Integer shId, @RequestParam Long id) {
        invoiceAgencyService.deleteFee(id, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("taxBureauRegions")
    @Operation(summary = "电子税务局可选地区")
    public Object taxBureauRegions() {
        return ResponseUtil.ok(invoiceAgencyService.taxBureauRegions());
    }

    @GetMapping("taxHappenRegions")
    @Operation(summary = "税收发生地区域")
    public Object taxHappenRegions() {
        return ResponseUtil.ok(invoiceAgencyService.taxHappenRegions());
    }

    @GetMapping("agencySetting")
    @Operation(summary = "获取代开设置")
    public Object agencySetting(@RequestShId Integer shId) {
        return ResponseUtil.ok(invoiceAgencyService.getSettingByShId(shId));
    }

    @PostMapping("saveSetting")
    @Operation(summary = "保存开票设置")
    public Object saveSetting(@RequestBody XhyInvoiceAgencySetting agencySetting) {
        invoiceAgencyService.saveSetting(agencySetting);
        return ResponseUtil.ok();
    }

    @GetMapping("contractSetting")
    @Operation(summary = "获取劳务合同模板")
    public Object contractSetting(@RequestShId Integer shId) {
        return ResponseUtil.ok(laborContractTemplateService.getByShId(shId));
    }

    @PostMapping("contractSetting")
    @Operation(summary = "保存劳务合同模板")
    public Object saveContractSetting(@RequestBody @Validated LaborContractTemplateSaveDto saveDto) {
        return ResponseUtil.ok(laborContractTemplateService.save(saveDto));
    }

    @GetMapping("exportFeeList")
    @Operation(summary = "导出劳务代开发放（Excel，与当前搜索条件一致、含全部页）")
    public Object exportFeeList(@RequestShId Integer shId, @RequestParam(required = false) String keyword, @RequestParam(required = false) Boolean onlyLoggedIn) {
        String url = invoiceAgencyService.exportFeeListToExcel(shId, keyword, onlyLoggedIn);
        return ResponseUtil.ok(url);
    }

    @PostMapping("importFeeList")
    @Operation(summary = "导入劳务代开发放（与导出表头一致）")
    public Object importFeeList(@RequestParam MultipartFile file, @RequestShId Integer shId) throws IOException {
        LaborAgencyImportResult result = invoiceAgencyService.importFeeListFromExcel(file, shId);
        return ResponseUtil.ok(result);
    }
}
