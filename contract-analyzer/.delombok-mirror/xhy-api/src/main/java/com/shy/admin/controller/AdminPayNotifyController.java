package com.shy.admin.controller;

import cn.hutool.core.collection.CollUtil;
import com.github.binarywang.wxpay.bean.request.WxPayRefundQueryRequest;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.shy.admin.aop.AdminPerm;
import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.RequestShId;
import com.shy.common.prop.WxPayProperties;
import com.shy.common.util.*;
import com.shy.db.bo.OrderSearchBo;
import com.shy.db.dto.InvoiceSaveDto;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.entity.*;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.enums.RegistrationStatusEnum;
import com.shy.db.pay.bo.PayNotifyRequestBo;
import com.shy.db.pay.context.PayHandlerContext;
import com.shy.db.pay.context.PayNotifyRequestParserChain;
import com.shy.db.pay.handler.AbstractPayHandler;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.service.*;
import com.shy.db.vo.BatchSyncInvoiceStatusVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/pay_notify")
@Tag(name = "订单api")
public class AdminPayNotifyController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private PayNotifyService payNotifyService;
    @Resource
    private InvoiceService invoiceService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private PayMchService payMchService;
    @Autowired
    private WxPayProperties wxPayProperties;
    @Autowired
    private PayHandlerContext payHandlerContext;
    @Autowired
    private ShipAddressService shipAddressService;
    @Autowired
    private PayNotifyRequestParserChain payNotifyRequestParserChain;
    @Resource
    private SignUpRequestService signUpRequestService;
    @Resource
    private SignUpUserService signUpUserService;
    @Resource
    private com.shy.db.service.UserApplyService userApplyService;
    @Resource
    private WxPayReconcileService wxPayReconcileService;
    @Autowired
    private COSClientUtils cosClientUtils;

    @GetMapping("detail")
    @Operation(summary = "订单详情")
    public Object detail(@RequestShId Integer shId, @RequestParam Integer pyId) {
        TkPayNotify notify = payNotifyService.getByIdAndShId(pyId, shId);
        if (notify == null) {
            return ResponseUtil.fail(456, "未找到支付订单！");
        }
        return ResponseUtil.ok(notify);
    }

    @PostMapping("delete")
    @AdminOperateLog(AdminOperateEnum.DELETE_PAY_NOTIFY)
    @Operation(summary = "删除订单")
    public Object delete(@RequestShId Integer shId, @OperateLogParam @RequestParam Integer id) {
        TkPayNotify notify = payNotifyService.getByIdAndShId(id, shId);
        if (notify == null) {
            return ResponseUtil.badArgumentValue();
        }

        //仅确认未到账的订单可删
        if (notify.getPayStatus() == -3) {
            AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
            payHandler.deleteRecord(notify);
            return ResponseUtil.ok();
        }
        return ResponseUtil.unSupport();
    }

    @GetMapping("/wxPayRecordList")
    @Operation(summary = "微信支付的流水")
    public Object wxPayRecordList(@RequestShId Integer shId,  Date startTime, Date endTime, Integer branchId, Integer orderType, Long subjectId, Integer payType, Integer flowType,
                                  @RequestParam(defaultValue = "1") Integer page,@RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> map = payNotifyService.getWxPayNotifyList(shId, startTime, endTime,branchId,payType,orderType, subjectId, flowType, page, limit);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/wxReconcile/list")
    @Operation(summary = "微信支付对账列表")
    public Object wxReconcileList(@RequestShId Integer shId,
                                  @RequestParam(required = false) Date startTime,
                                  @RequestParam(required = false) Date endTime,
                                  @RequestParam(required = false) Integer status,
                                  @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer limit) {
        return ResponseUtil.ok(wxPayReconcileService.list(shId, startTime, endTime, status, page, limit));
    }

    @GetMapping("/wxReconcile/detail")
    @Operation(summary = "微信支付对账详情")
    public Object wxReconcileDetail(@RequestShId Integer shId, @RequestParam Long reconcileId) {
        return ResponseUtil.ok(wxPayReconcileService.detail(shId, reconcileId));
    }

    @GetMapping("/wxReconcile/checkDate")
    @Operation(summary = "检查账单日期是否已导入")
    public Object wxReconcileCheckDate(@RequestShId Integer shId, @RequestParam String billDate) {
        return ResponseUtil.ok(wxPayReconcileService.checkDate(shId, billDate));
    }

    @PostMapping("/wxReconcile/importBill")
    @Operation(summary = "导入微信支付对账单")
    public Object wxReconcileImportBill(@RequestShId Integer shId, @RequestParam String billDate, @RequestParam MultipartFile file) {
        return ResponseUtil.ok(wxPayReconcileService.importBill(shId, billDate, file));
    }

    @PostMapping("/wxReconcile/delete")
    @Operation(summary = "清空微信支付对账")
    public Object wxReconcileDelete(@RequestShId Integer shId,
                                    @RequestParam(required = false) Long reconcileId,
                                    @RequestParam(required = false) String billDate) {
        wxPayReconcileService.clear(shId, reconcileId, billDate);
        return ResponseUtil.ok();
    }

    @PostMapping("/wxReconcile/rerun")
    @Operation(summary = "重新执行微信支付对账")
    public Object wxReconcileRerun(@RequestShId Integer shId, @RequestParam Long reconcileId) {
        wxPayReconcileService.rerun(shId, reconcileId);
        return ResponseUtil.ok();
    }

    @PostMapping("/wxReconcile/updateDetail")
    @Operation(summary = "人工修改微信支付对账明细")
    public Object wxReconcileUpdateDetail(@RequestShId Integer shId,
                                          @RequestParam Long detailId,
                                          @RequestParam(required = false) String matchResult,
                                          @RequestParam(required = false) String remark) {
        wxPayReconcileService.updateDetail(shId, detailId, matchResult, remark);
        return ResponseUtil.ok();
    }

    @GetMapping("/exportWxPayRecord")
    @Operation(summary = "导出微信支付的流水")
    public Object exportWxPayRecord(@RequestShId Integer shId,  Date startTime, Date endTime, Integer branchId, Integer orderType, Long subjectId, Integer payType, Integer flowType) {
        String url = payNotifyService.exportWxPayRecord(shId, startTime, endTime,branchId,orderType,subjectId, payType, flowType);
        return ResponseUtil.ok(url);
    }

    @GetMapping("/invoice/detail")
    @Operation(summary = "获取发票详情")
    public Object getInvoiceDetailByNotifyId(@RequestShId Integer shId, @RequestParam Long invoiceId,@RequestParam Integer notifyId) {
        TkPayNotify notify = payNotifyService.getByIdAndShId(notifyId, shId);
        if (notify == null) {
            return ResponseUtil.fail(456, "未找到支付订单！");
        }
        payHandlerContext.getPayHandler(notify.getOrderType()).curCanInvoice(notify);
        ZpInvoiceRecord record = payNotifyService.getInvoiceDetailByNotifyId(notify, invoiceId);
        return ResponseUtil.ok(record);
    }

    @GetMapping("/autoInvoiceData")
    @Operation(summary = "获取自动开票数据",parameters = {
            @Parameter(name = "notifyId", description = "订单id", required = true)
    })
    public Object autoInvoiceData(@RequestShId Integer shId, @RequestParam Integer notifyId) {
        payNotifyService.validatePayNotify(notifyId, shId);
        ArInvoicePreReceiveDto invoiceData = payNotifyService.autoInvoiceData(notifyId);
        return ResponseUtil.ok(invoiceData);
    }

    @PostMapping("/batchAutoInvoice")
    @AdminOperateLog(AdminOperateEnum.SERVICE_ORDER_INVOICE)
    @Operation(summary = "批量自动开票", parameters = {
            @Parameter(name = "notifyId", description = "订单id", required = true)
    })
    @Idempotent
    public Object batchAutoInvoice(@RequestShId Integer shId, @OperateLogParam @RequestParam List<Integer> notifyIds, String appId, @RequestUser Long optUserId) {

        payNotifyService.batchAutoInvoice(shId, notifyIds, optUserId, appId);
        return ResponseUtil.ok();
    }

    @GetMapping("/invoice/getDetailByPayId")
    @Operation(summary = "根据订单id获取发票详情")
    public Object getInvoiceDetailByPayId(@RequestShId Integer shId, @RequestParam Integer notifyId){
        TkPayNotify notify = payNotifyService.getByIdAndShId(notifyId, shId);
        if (notify == null) {
            return ResponseUtil.fail(456, "未找到支付订单！");
        }
        ZpInvoiceRecord record = invoiceService.getInvoiceDetailByOrder(notify);
        return ResponseUtil.ok(record);
    }

    @GetMapping("/invoice/operateLogList")
    @Operation(summary = "发票操作记录列表")
    public Object invoiceOperateLogList(@RequestShId Integer shId,
                                        @RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer limit,
                                        @RequestParam(required = false) Date startTime,
                                        @RequestParam(required = false) Date endTime) {
        Map<String, Object> map = invoiceService.getInvoiceOperateLogList(shId, startTime, endTime, page, limit);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/invoice/exportOperateLog")
    @Operation(summary = "导出发票操作记录")
    public Object exportInvoiceOperateLog(@RequestShId Integer shId,
                                          @RequestParam(required = false) Date startTime,
                                          @RequestParam(required = false) Date endTime) {
        String url = invoiceService.exportInvoiceOperateLog(shId, startTime, endTime);
        return ResponseUtil.ok(url);
    }

    @GetMapping("orderDetail")
    @Operation(summary = "获取订单详情列表")
    public Object orderDetail(@RequestShId Integer shId, @RequestParam Integer notifyId){
        return ResponseUtil.ok(payNotifyService.getOrderDetail(shId, notifyId));
    }

    /**
     * 发送开票通知
     * @return
     * @throws ExecutionException
     * @throws InterruptedException
     */
    @PostMapping("invoice/notify")
    @Operation(summary = "发送开票通知")
    public Object invoiceNotify(@RequestShId Integer shId, @RequestParam Long invoiceId, @RequestParam Integer notifyId) throws ExecutionException, InterruptedException {
        payNotifyService.validatePayNotify(notifyId, shId);
        payNotifyService.invoiceNotify(invoiceId, notifyId);
        return ResponseUtil.ok();
    }

    @PostMapping("invoice/markNotRequire")
    @AdminOperateLog(AdminOperateEnum.SERVICE_ORDER_NO_INVOICE)
    @Operation(summary = "修改订单为无需开票")
    public Object markInvoiceNotRequire(@RequestShId Integer shId,
                                        @RequestParam Long invoiceId,
                                        @OperateLogParam @RequestParam(required = false) Integer notifyId) {
        if (notifyId != null) {
            payNotifyService.validatePayNotify(notifyId, shId);
        }
        invoiceService.markNotRequire(invoiceId, shId);
        return ResponseUtil.ok();
    }

    /**
     * 提交开票
     *
     * @param invoiceSaveDto
     * @return
     */
    @PostMapping("/invoice/save")
    @AdminOperateLog(AdminOperateEnum.SERVICE_ORDER_INVOICE)
    @Operation(summary = "提交开票")
    public Object saveInvoiceRecord(@RequestShId Integer shId, @OperateLogParam @Validated(Valid.Create.class) @RequestBody InvoiceSaveDto invoiceSaveDto) {
        payNotifyService.validatePayNotify(invoiceSaveDto.getNotifyId(), shId);
        payNotifyService.saveInvoiceRecordAndNotify(invoiceSaveDto);
        return ResponseUtil.ok();
    }

    @PostMapping("/invoice/update")
    @AdminOperateLog(AdminOperateEnum.SERVICE_ORDER_UPDATE_INVOICE)
    @Operation(summary = "修改开票信息")
    public Object updateInvoiceRecord(@RequestShId Integer shId, @OperateLogParam @Validated(Valid.Create.class) @RequestBody InvoiceSaveDto invoiceSaveDto) {
        payNotifyService.validatePayNotify(invoiceSaveDto.getNotifyId(), shId);
        payNotifyService.saveInvoiceRecordAndNotify(invoiceSaveDto);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchInvoice")
    @AdminOperateLog(AdminOperateEnum.SERVICE_ORDER_INVOICE)
    @Operation(summary = "批量修改开票状态")
    public Object batchInvoice(@RequestShId Integer shId, @OperateLogParam @RequestParam List<Integer> notifyIds) {
        payNotifyService.batchInvoice(shId, notifyIds);
        return ResponseUtil.ok();
    }

    /**
     * 从第三方批量同步订单开票状态（如票税通 {@link com.shy.db.eleInvoice.handler.impl.PstEleInvoiceHandler#syncInvoiceData}），并更新 zp_invoice_record。
     */
    @PostMapping("/invoice/syncInvoiceData")
    @Operation(summary = "批量同步第三方开票状态并更新发票记录", parameters = {
            @Parameter(name = "shId", description = "商会id", required = true),
            @Parameter(name = "notifyIds", description = "订单id列表（支付记录id）", required = true)
    })
    public Object syncInvoiceData(@RequestShId Integer shId, @RequestParam List<Integer> notifyIds) {
        BatchSyncInvoiceStatusVo vo = payNotifyService.batchSyncInvoiceStatusFromThirdParty(shId, notifyIds);
        return ResponseUtil.ok(vo);
    }

    @PostMapping("updateRolePayModel")
    @Operation(summary = "更新会费模式")
    public Object updateRolePayModel(@RequestShId Integer shId, @RequestBody List<ZpRole> roles) {
        roleService.batchUpdateRoles(roles, shId);
        return ResponseUtil.ok();
    }

    /**
     * 支付列表
     */
    @PostMapping("orderList")
    @Operation(summary = "服务订单列表", parameters = {
            @Parameter(name = "subjectId", description = "搜索事项列表中的subjectId"),
            @Parameter(name = "feeId", description = "搜索支付票种选项"),
            @Parameter(name = "orderType", description = "支付类型 3活动 5培训 6考试 8证书申领，参考枚举 orderTypeEnum"),
            @Parameter(name = "paySubjectName", description = "被支付对象名称（选填，模糊匹配：会费/入会匹配会员姓名或单位名，报名类匹配报名人姓名）"),
            @Parameter(name = "sortBy", description = "排序字段名称 当前支持companyName"),
            @Parameter(name = "sortType", description = "排序类型 asc desc")
    })
    public Object orderList(@RequestBody OrderSearchBo searchBo) {
        Map<String, Object> map = payNotifyService.getOrderList(searchBo);
        return ResponseUtil.ok(map);
    }

    @PostMapping("adminPayLive")
    @Operation(summary = "现场缴费")
    public Object adminPayLive(@RequestShId Integer shId, @RequestParam Integer notifyId) {
        payNotifyService.validatePayNotify(notifyId, shId);
        payNotifyService.adminPayLive(notifyId);
        return ResponseUtil.ok();
    }

    @PostMapping("exportOrderList")
    @Operation(summary = "服务订单导出")
    public Object exportOrderList(@RequestBody OrderSearchBo  searchBo) {
        String url = payNotifyService.exportOrderListPage(searchBo);
        return ResponseUtil.ok(url);
    }

    @GetMapping("shipAddress")
    @Operation(summary = "获取收货地址")
    public Object shipAddress(@RequestShId Integer shId, @RequestParam Integer addressId) {
        XhyShipAddress address = shipAddressService.getAddress(addressId, shId);
        if (address == null) {
            return ResponseUtil.fail(456, "未找到收货地址！");
        }
        return ResponseUtil.ok(address);
    }

    @PostMapping("updateExpressNo")
    @Operation(summary = "更新快递单号")
    public Object updateExpressNo(@RequestShId Integer shId, @RequestParam Integer notifyId, @RequestParam String expressNo) {
        payNotifyService.validatePayNotify(notifyId, shId);
        payNotifyService.updateExpressNo(notifyId, expressNo);
        return ResponseUtil.ok();
    }

    @GetMapping("refundQuery")
    @Operation(summary = "查询退款状态")
    public Object refundQuery(@RequestShId Integer shId, @RequestParam Integer notifyId) throws WxPayException {
        TkPayNotify notify = payNotifyService.getByIdAndShId(notifyId, shId);
        if (notify == null) {
            return ResponseUtil.fail(456, "未找到支付订单！");
        }
        TkPayMch payMch = payMchService.getById(notify.getPayAccountId());
        WxPayConfig payConfig = wxPayProperties.copy2Config();
        if (payMch.getType() == 1) {
            payConfig.setAppId(payMch.getAppid());
            payConfig.setMchId(payMch.getMchId());
            payConfig.setMchKey(payMch.getMchKey());
            payConfig.setKeyContent(cosClientUtils.getFileBytesFromUrl(payMch.getPayCert()));
        } else if (payMch.getType() == 2) {
            payConfig.setSubAppId(payMch.getAppid());
            payConfig.setSubMchId(payMch.getMchId());
            payConfig.setKeyContent(cosClientUtils.getFileBytesFromUrl(wxPayProperties.getCertUrl()));
        }

        WxPayService payService = new WxPayServiceImpl();
        payService.setConfig(payConfig);

        WxPayRefundQueryRequest refundRequest = new WxPayRefundQueryRequest();
        refundRequest.setOutRefundNo(notify.getOutTradeNo());
        refundRequest.setOutTradeNo(notify.getOutTradeNo());
        refundRequest.setTransactionId(notify.getTransactionId());
        WxPayRefundQueryResult result = payService.refundQuery(refundRequest);

        return ResponseUtil.ok(result);
    }

    /**
     * 统一退款接口
     *
     * @param shId     用于检验token合法性
     * @param notifyId 订单id
     */
    @PostMapping("refund")
    @AdminOperateLog(AdminOperateEnum.SERVICE_ORDER_REFUND)
    @Operation(summary = "统一退款接口")
    @Idempotent
    public Object refund(@RequestShId Integer shId, @OperateLogParam @RequestParam Integer notifyId) {
        TkPayNotify notify = payNotifyService.getByIdAndShId(notifyId, shId);
        if (notify == null) {
            return ResponseUtil.fail(-1, "未找到支付信息！");
        }
        if (notify.getPayStatus() != 1) {
            return ResponseUtil.fail(456, "订单未到账，无法处理退款！");
        }
        if (notify.getRefundStatus() == RefundStatusEnum.REFUND_SUCCESS.getStatus()) {
            return ResponseUtil.fail(456, "订单已退款，请勿重复提交！");
        }
        if (notify.getRefundStatus() == RefundStatusEnum.REFUNDING.getStatus()) {
            return ResponseUtil.fail(456, "订单退款中，请勿重复发起！");
        }
        // 入会申请订单（orderType=7）保护：已通过申请需要先完成会员退会，再由退会列表发起退费。
        if (Objects.equals(notify.getOrderType(), OrderTypeEnum.MEMBER_APPLY.getOrderType())) {
            java.util.List<com.shy.db.entity.XhyMemberApply> applies = userApplyService.findByPayId(notify.getId());
            boolean hasPassedApply = applies != null && applies.stream()
                    .anyMatch(e -> e.getAuditStatus() != null && e.getAuditStatus() == 1);
            if (hasPassedApply) {
                return ResponseUtil.fail(-1, "订单存在已通过的入会申请，请前往【退会列表】发起退会退费！");
            }
        }

        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());

        if (!payHandler.supportRefund()) {
            return ResponseUtil.fail(-1, "当前订单暂不支持退款！");
        }

        payNotifyService.initiateOrderRefund(notify);
        return ResponseUtil.ok("已发起退款，请稍后查看退款状态！");
    }

    @PostMapping("refund/notify")
    @Operation(summary = "退款回调")
    public Object refundNotify(HttpServletRequest request) throws IOException {
        PayNotifyRequestBo requestBo = payNotifyRequestParserChain.parseRefund(request, wxPayProperties.getMchKey());
        if (requestBo == null) {
            logger.error("退款回调未解析到参数");
            return null;
        }
        String outTradeNo = requestBo.getOutTradeNo();
        logger.info("退款订单号：{}", outTradeNo);
        TkPayNotify notify = payNotifyService.getByTradeNo(outTradeNo);
        if (notify == null) {
            logger.error("退款订单号未查询到数据：{}", outTradeNo);

            return requestBo.getFailMsg();
        }
        if (Objects.equals(notify.getRefundStatus(), RefundStatusEnum.REFUND_SUCCESS.getStatus())) {
            // 幂等：退款已成功（refund_status=3）直接回执成功，避免渠道重试重复执行业务落地。
            // 原判据是 pay_status=-1（只有全额退款成功才会顺带置 -1），改为按退款状态判定，语义归位。
            return requestBo.getSuccessMsg();
        }

        if (requestBo.getRefundSuccess()) {
            AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
            payHandler.doRefund(notify);

            logger.info("退款回调成功，订单号：{}", outTradeNo);
            return requestBo.getSuccessMsg();
        }

        logger.info("退款回调失败，订单号：{},退款状态：{}", outTradeNo, requestBo.getResultCode());
        return requestBo.getFailMsg();
    }

    @PostMapping("signUpPartRefund")
    @AdminOperateLog(AdminOperateEnum.SERVICE_ORDER_PART_REFUND)
    @Operation(summary = "报名部分退款")
    public Object partRefund(@RequestShId Integer shId, @OperateLogParam @RequestParam Long requestId,
                             @RequestParam List<Long> signUpUserIds){
        AssertUtils.error(CollUtil.isEmpty(signUpUserIds), "请选择需要取消报名人员");
        XhySignUpRequest request = signUpRequestService.getByIdAndShId(requestId, shId);
        AssertUtils.error(request == null, "订单不存在");
        if(request.getCodeId() > 0){
            XhySignUpCode signUpCode = signUpRequestService.getCodeById(request.getCodeId());
            AssertUtils.error(CommonUtil.isBlank(signUpCode.getDisCompanyName()), "通过企业码报名的用户不能部分取消");
        }

        List<XhySignUpUser> signUpUserList = signUpUserService.getByIds(signUpUserIds);
        AssertUtils.error(CollUtil.isEmpty(signUpUserList), "未找到报名用户");
        for (XhySignUpUser signUpUser : signUpUserList) {
            AssertUtils.error(!Objects.equals(signUpUser.getShId(), shId), "报名用户不属于当前协会");
        }

        List<XhySignUpUser> list = signUpUserList.stream().filter(e -> e.getRegistrationStatus() != 1).collect(Collectors.toList());
        AssertUtils.error(!list.isEmpty(), "当前用户不能退款");

        if(request.getPyId() == 0){
            //订单无需支付，直接取消
            signUpUserService.signUpCancel(signUpUserList, request, true);
            return ResponseUtil.ok();
        }

        BigDecimal refundFee = signUpUserList.stream().map(XhySignUpUser::getCost).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);

        TkPayNotify notify = payNotifyService.getByIdAndShId(request.getPyId(), shId);
        AssertUtils.error(notify == null, "未找到支付信息");
        AssertUtils.error(notify.getPayStatus() != 1, "订单未到账，无法处理退款！");
        //AssertUtils.error(notify.getActualFee().compareTo(BigDecimal.ZERO) <= 0, "订单支付金额为0，不能退款");
        AssertUtils.error(notify.getTotalFee().compareTo(notify.getOrderFee()) != 0, "订单已改过价，不能部分退款");

        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());

        XhyPayLog payLog = payNotifyService.createPayLog(shId, request.getPyId(), refundFee, signUpUserIds, 0, 2);

        if(refundFee.compareTo(BigDecimal.ZERO) == 0){
            //如果退款金额为0，则直接取消报名
            payHandler.partRefund(payLog);
            return ResponseUtil.ok();
        }

        if (!payHandler.supportPartRefund()) {
            return ResponseUtil.fail(-1, "当前订单暂不支持退款！");
        }

        // 非小程序支付 直接走退款逻辑
        if (!Objects.equals(notify.getPayType(), PayTypeEnum.MINA_PAY.getPayType())
                && !Objects.equals(notify.getPayType(), PayTypeEnum.WECHAT_PAY.getPayType())) {
            payHandler.partRefund(payLog);
            return ResponseUtil.ok();
        }

        try {
            payHandler.prePartRefund(payLog, notify);
        } catch (Exception e) {
            payNotifyService.cleanupFailedPartRefund(payLog, signUpUserIds);
            throw e;
        }
        signUpUserService.updateRegisterStatusByIds(signUpUserIds, RegistrationStatusEnum.REFUNDING.getStatus());

        if (notify.getRefundStatus().equals(RefundStatusEnum.REFUND_SUCCESS.getStatus())) {
            payHandler.partRefund(payLog);
        }

        return ResponseUtil.ok("已发起退款，请稍后查看退款状态！");
    }

    @PostMapping("partRefund/notify")
    @Operation(summary = "部分退款回调")
    public Object signUpPartRefundNotify(HttpServletRequest request) throws IOException {
        PayNotifyRequestBo requestBo = payNotifyRequestParserChain.parseRefund(request, wxPayProperties.getMchKey());
        if (requestBo == null) {
            logger.error("退款回调未解析到参数");
            return null;
        }
        String outTradeNo = requestBo.getOutTradeNo();
        logger.info("退款订单号：{}", outTradeNo);
        TkPayNotify notify = payNotifyService.getByTradeNo(outTradeNo);
        if (notify == null) {
            logger.error("退款订单号未查询到数据：{}", outTradeNo);

            return requestBo.getFailMsg();
        }
        if (Objects.equals(notify.getRefundStatus(), RefundStatusEnum.REFUND_SUCCESS.getStatus())) {
            // 幂等：全额退款已成功（refund_status=3，与 pay_status=-1 同时写入）时无需再处理部分退款回调
            return requestBo.getSuccessMsg();
        }

        String outRefundNo = requestBo.getOutRefundNo();
        logger.info("outRefundNo：{}", outRefundNo);
        XhyPayLog payLog = payNotifyService.getPayLogById(Long.valueOf(outRefundNo));
        if (payLog == null) {
            logger.error("退款流水未查询到数据：{}", outRefundNo);
            return requestBo.getFailMsg();
        }
        if (payLog.getStatus() == 1) {
            return requestBo.getSuccessMsg();
        }

        if (requestBo.getRefundSuccess()) {
            AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
            payHandler.partRefund(payLog);

            logger.info("退款回调成功，订单号：{}", outTradeNo);
            return requestBo.getSuccessMsg();
        }

        logger.info("退款回调失败，订单号：{},退款状态：{}", outTradeNo, requestBo.getResultCode());
        return requestBo.getFailMsg();
    }

    @PostMapping("updateNote")
    @Operation(summary = "修改订单备注")
    public Object updateNote(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam String note) {
        payNotifyService.validatePayNotify(id, shId);
        TkPayNotify notify = new TkPayNotify();
        notify.setId(id);
        notify.setNote(note);
        payNotifyService.updateById(notify);

        return ResponseUtil.ok();
    }

    @GetMapping("offlinePayRecords")
    @Operation(summary = "对公转账列表")
    public Object offlinePayRecords(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, String keyword,
                                    @RequestParam(defaultValue = "10") Integer limit, Integer payStatus, Long subjectId,
                                    Integer payOrder,@RequestParam(defaultValue = "3") Integer payType,
                                    Integer orderType,  String memberName, Integer branchId,
                                    @RequestParam(required = false) Date startTime, @RequestParam(required = false) Date endTime) {
        Map<String, Object> map = payNotifyService.getOfflinePayRecords(shId, payStatus, orderType, keyword, page,
                limit, startTime, endTime, memberName, branchId, subjectId, payOrder, payType);
        return ResponseUtil.ok(map);
    }

    @GetMapping("exportOfflinePays")
    @Operation(summary = "对公转账列表导出")
    public Object exportOfflinePays(@RequestShId Integer shId, String keyword, Integer payStatus,
                                    Integer orderType,Long subjectId, String memberName, @RequestParam(defaultValue = "3") Integer payType,
                                    @RequestParam(required = false) Date startTime, @RequestParam(required = false) Date endTime, Integer branchId) {
        String url = payNotifyService.exportOfflinePayPage(shId, payStatus, orderType, keyword, startTime, endTime, memberName, branchId, subjectId, payType);
        return ResponseUtil.ok(url);
    }

    /**
     * 对公转账审核
     *
     * @param notifyId  订单id
     * @param payStatus 支付状态
     * @param payTicket 支付凭证
     * @param note      备注
     */
    @PostMapping("updateOfflinePay")
    @AdminOperateLog(AdminOperateEnum.OFFLINE_PAY_AUDIT)
    @Operation(summary = "对公转账审核")
    @Idempotent
    public Object updateOfflinePay(@RequestShId Integer shId,
                                   @OperateLogParam @RequestParam Integer notifyId,
                                   @RequestParam Integer payStatus, String payTicket,
                                   String note, String tips, BigDecimal totalFee,
                                   @RequestUser Long userId) {
        payNotifyService.validatePayNotify(notifyId, shId);
        // 审核写库 + 到账后业务 + 支付流水收口在 service 事务内（Controller 不持事务）
        payNotifyService.handleOfflinePayAudit(notifyId, payStatus, payTicket, note, tips, totalFee, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("reject")
    @AdminOperateLog(AdminOperateEnum.OFFLINE_PAY_AUDIT)
    @Operation(summary = "驳回修改", parameters = {
            @Parameter(name = "notifyId", description = "支付记录id"),
            @Parameter(name = "tips", description = "驳回理由"),
            @Parameter(name = "note", description = "备注")
    })
    public Object reject(@RequestShId Integer shId,
                         @OperateLogParam @RequestParam Integer notifyId,
                         @RequestParam(required = false) String tips,
                         @RequestParam(required = false) String note) {
        payNotifyService.validatePayNotify(notifyId, shId);
        payNotifyService.reject(notifyId, tips, note);
        return ResponseUtil.ok();
    }

    /** 单条快捷操作也使用此入口；每笔独立审核，返回成功数量和逐笔失败原因。 */
    @PostMapping("batchAuditOfflinePay")
    @AdminPerm("tranBuss.audit")
    @AdminOperateLog(AdminOperateEnum.OFFLINE_PAY_AUDIT)
    @Idempotent(ttlSeconds = 120)
    @Operation(summary = "对公转账批量审核（最多100笔，保留原金额、凭证和备注）")
    public Object batchAuditOfflinePay(@RequestShId Integer shId,
                                      @OperateLogParam @RequestParam List<Integer> notifyIds,
                                      @RequestParam Integer payStatus,
                                      @RequestParam(required = false) String tips,
                                      @RequestUser Long userId) {
        return ResponseUtil.ok(payNotifyService.batchAuditOfflinePay(shId, notifyIds, payStatus, tips, userId));
    }

    @PostMapping("noPayOrderInform")
    @Operation(summary = "无支付凭证通知")
    public Object noPayOrderInform(@RequestShId Integer shId, @RequestParam List<Integer> notifyIds){
        if (CollUtil.isEmpty(notifyIds)) {
            return ResponseUtil.badArgumentValue();
        }
        for (Integer notifyId : notifyIds) {
            payNotifyService.validatePayNotify(notifyId, shId);
        }
        payNotifyService.noPayOrderInform(notifyIds);
        return ResponseUtil.ok();
    }

    @PostMapping("refundRefuse")
    @AdminOperateLog(AdminOperateEnum.SERVICE_ORDER_REFUSE_REFUND)
    @Operation(summary = "拒绝退款")
    public Object refundRefuse(@RequestShId Integer shId, @OperateLogParam @RequestParam Integer notifyId) {
        TkPayNotify notify = payNotifyService.getByIdAndShId(notifyId, shId);
        if (notify == null) {
            return ResponseUtil.fail(456, "未找到支付订单！");
        }
        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
        payHandler.refundRefuse(notify);

        return ResponseUtil.ok();
    }

    /**
     * 活动缴费未到账提醒
     */
    @PostMapping("/not_found/notify")
    @Operation(summary = "对公转账未到账提醒")
    public Object activityFeeNotify(@RequestShId Integer shId, @RequestParam Integer payNotifyId, @RequestParam(defaultValue = "") String itemName) {
        payNotifyService.validatePayNotify(payNotifyId, shId);
        payNotifyService.activityFeeReminder(payNotifyId, itemName);
        return ResponseUtil.ok();
    }
}
