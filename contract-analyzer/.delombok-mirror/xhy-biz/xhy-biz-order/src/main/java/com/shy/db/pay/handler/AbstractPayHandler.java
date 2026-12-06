package com.shy.db.pay.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONObject;
import com.github.binarywang.wxpay.bean.order.WxPayMpOrderResult;
import com.github.binarywang.wxpay.bean.order.WxPayNativeOrderResult;
import com.github.binarywang.wxpay.bean.request.WxPayRefundRequest;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderRequest;
import com.github.binarywang.wxpay.bean.result.WxPayRefundResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.google.common.collect.Maps;
import com.shy.common.enums.Constants;
import com.shy.common.prop.WxPayProperties;
import com.shy.common.util.*;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.*;
import com.shy.db.enums.*;
import com.shy.db.pay.util.FuiouPayUtil;
import com.shy.db.pay.util.HfPayUtil;
import com.shy.db.pay.util.HuaXiaPayUtil;
import com.shy.db.pay.util.InvoiceNameUtils;
import com.shy.db.pay.util.YiLingPayUtil;
import com.shy.db.service.InvoiceService;
import com.shy.db.service.PayInvoiceSettingService;
import com.shy.db.service.PayMchService;
import com.shy.db.service.PayNotifyService;
import com.shy.db.spi.order.OfflinePayAuditNotifySpi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * @author lxl
 * @date 2022/2/15
 * @desc
 */
public abstract class AbstractPayHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AbstractPayHandler.class);
    // 全仓 @Lazy 清零（#4049）：这两处原为遮蔽「PayNotifyServiceImpl → PayHandlerContext → 各 handler → PayNotifyService」
    // 装配环；PayHandlerContext 改为在 ContextRefreshedEvent 里 getBeansOfType 取 handler（无注入边）后环已不存在，
    // 注入改回 eager。注意本类无组件注解（抽象基类），扫描器整文件跳过，改动只能靠禁环启动复核。
    @Autowired
    protected PayNotifyService payNotifyService;
    @Autowired
    private OfflinePayAuditNotifySpi offlinePayAuditNotifySpi;
    @Autowired
    private InvoiceService invoiceService;
    @Autowired
    private PayInvoiceSettingService payInvoiceSettingService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private PayMchService payMchService;
    @Autowired
    private WxPayProperties wxPayProperties;
    /**
     * 下单写库段用程序化事务：写库提交后才调支付网关（外部 HTTP 不得在事务内）
     */
    @Autowired
    private TransactionTemplate transactionTemplate;
    /**
     * 移领退款「渠道退款号 → 我方订单号」的 Redis 关联有效期（见 preRefund / prePartRefund 的写入）。
     * <p>
     * 原为 30 分钟：渠道退款到账经常晚于 30 分钟，回调解析时取不到关联会直接丢弃回执，订单永久停在「退款中」。
     * 这里放宽到 7 天；解析侧另有「回调自带订单号」兜底分支。彻底解决需要把关联落库（后续改造项）。
     */
    private static final int THIRD_REFUND_ID_TTL_SECONDS = 7 * 24 * 60 * 60;

    /**
     * 不同实现的处理器实现缴费各自添加订单后的逻辑
     *
     * @param order 前端请求参数
     * @param login
     */
    public abstract TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login);

    /**
     * 支付前的校验逻辑
     *
     * @param order 前端请求参数
     * @param login 用户登录记录
     */
    protected abstract void valid(MinaPreOrderDto order, ZpLogin login);

    /**
     * 处理支付成功后的逻辑
     */
    @Transactional(rollbackFor = Exception.class)
    public abstract void handlerAfterNotify(TkPayNotify payNotify);

    public Object preOrder(MinaPreOrderDto order, ZpLogin login, boolean isNative) {
        // ===== 事务外段：只读准备 + 校验（各 handler 的 valid 均为只读，含跨服务 Feign 读，故不占事务）=====
        TkPayMch payMch = payMchService.getByShId(order.getShId(), 1);
        SignUpTypeEnum signUpTypeEnum = SignUpTypeEnum.getByType(order.getSignType());
        if (signUpTypeEnum != null) {
            order.setOrderType(signUpTypeEnum.getOrderType());
        }
        //支付配置
        Long subjectId = getPaySettingSubjectId(order.getOrderSn());
        ZpPayInvoiceSetting payInvoiceSetting = payInvoiceSettingService.getPayInvoiceSetting(order.getShId(), subjectId, order.getOrderType());
        if (payInvoiceSetting != null && payInvoiceSetting.getPayAccountId() > 0) {
            payMch = payMchService.getById(payInvoiceSetting.getPayAccountId());
        }
        if (payInvoiceSetting != null && payInvoiceSetting.getTicketMust() != null && payInvoiceSetting.getTicketMust()) {
            AssertUtils.error(!order.getInvoice() || CollUtil.isEmpty(order.getInvoiceHeaderAnswer().getAnswers()), "发票信息必填！");
        }
        if (null == payMch) {
            throw new ValidateException("没有开通支付功能");
        }
        order.setOffline(false);
        //校验
        valid(order, login);
        //支付类型
        Integer payType = isNative ? PayTypeEnum.WECHAT_PAY.getPayType() : PayTypeEnum.MINA_PAY.getPayType();
        order.setPayType(payType);
        // ===== 事务段：只包写（各自业务数据 / 发票 / 支付单），不含任何外部调用 =====
        // payMch 在上面被重新赋值过，lambda 内需用 final 引用
        final TkPayMch finalPayMch = payMch;
        TkPayNotify payNotify = transactionTemplate.execute(status -> {
            //处理各自的业务逻辑
            TkPayNotify notify = doSelf(order, login);
            if (notify.getPayStatus() != null && notify.getPayStatus() == 1) {
                throw new ValidateException("订单已支付，请刷新页面查看！");
            }
            //保存发票信息
            Long invoiceId = setInvoiceInfo(order, invoiceService, order.getFee(), payInvoiceSetting);
            notify.setInvoiceId(invoiceId);
            notify.setPayType(payType);
            notify.setPayAccountId(finalPayMch.getId());
            notify.setDeleted(0);
            //如果是已有订单需要重置outTradeNo，防止发起支付失败
            notify.setOutTradeNo(payNotifyService.genOutTradeNo());
            payNotifyService.saveOrUpdate(notify);
            return notify;
        });
        // ===== 事务后段：调支付网关（外部 HTTP 一律放在事务提交之后）=====
        //支付事项
        String title = payNotifyService.getTitle(payNotify);
        if (StringUtils.isBlank(title)) {
            title = OrderTypeEnum.getInstance(order.getOrderType()).getDesc();
        }
        //不能超过127个字节
        if (title.length() > 30) {
            title = title.substring(0, 30);
        }
        // 第三方支付（汇付天下） hf
        if (payMch.getType() == 5) {
            if (isNative) {
                throw new ValidateException("暂不支持网页端支付,请前往官方小程序登录后缴费！");
            }
            JSONObject payInfo = HfPayUtil.prePay(order.getFee(), title, payMch.getMchId(), wxPayProperties.getNotifyUrl(), payMch.getAppid(), login.getWxOpenId(), payNotify.getOutTradeNo(), payNotify.getId());
            payInfo.put("outTradeNo", payNotify.getOutTradeNo());
            return ResponseUtil.ok(payInfo);
        }
        //第三方支付（移领）
        if (payMch.getType() == 6) {
            if (isNative) {
                throw new ValidateException("暂不支持移领支付,请联系管理员！");
            } else {
                return YiLingPayUtil.getPayResult(login.getWxOpenId(), order.getFee(), payNotify.getOutTradeNo(), payMch, wxPayProperties.getNotifyUrl());
            }
        }
        //第三方支付（富友）
        if (payMch.getType() == 7) {
            if (isNative) {
                throw new ValidateException("暂不支持网页端支付,请前往官方小程序登录后缴费！");
            } else {
                return FuiouPayUtil.prePay(login.getWxOpenId(), order.getFee(), payNotify.getOutTradeNo(), payMch, wxPayProperties.getNotifyUrl());
            }
        }
        //江苏医院协会定制支付
        if (payMch.getType() == 494) {
            if (isNative) {
                throw new ValidateException("暂不支持,请联系管理员！");
            } else {
                return getHuaXiaPayResult(login.getWxOpenId(), order.getFee(), payNotify.getOutTradeNo(), wxPayProperties.getNotifyUrl(), title);
            }
        }
        if (isNative) {
            //设置支付类型为扫码支付
            WxPayConfig payConfig = wxPayProperties.copy2Config();
            payConfig.setTradeType("NATIVE");
            return getWxPayNativePreResult(order.getFee(), payMch, payNotify, payConfig, title);
        }
        return getWxPayPreResult(login.getWxOpenId(), order.getFee(), payMch, payNotify, wxPayProperties.copy2Config(), title);
    }

    private Object getHuaXiaPayResult(String wxOpenId, BigDecimal fee, String outTradeNo, String notifyUrl, String title) {
        JSONObject payInfo = HuaXiaPayUtil.pay(wxOpenId, fee, notifyUrl, outTradeNo, title);
        payInfo.put("outTradeNo", outTradeNo);
        return ResponseUtil.ok(payInfo);
    }

    public Long setInvoiceInfo(MinaPreOrderDto order, InvoiceService invoiceService, BigDecimal fee, ZpPayInvoiceSetting payInvoiceSetting) {
        if (!order.getInvoice()) {
            return null;
        }
        AssertUtils.error(CollUtil.isEmpty(order.getInvoiceHeaderAnswer().getAnswers()), "发票信息必填！");
        ZpInvoiceRecord invoiceRecord = new ZpInvoiceRecord();
        BeanUtils.copyProperties(order, invoiceRecord);
        invoiceRecord.setInvoiceReceiverAnswer(order.getInvoiceReceiverAnswer());
        invoiceRecord.setInvoiceHeaderAnswer(order.getInvoiceHeaderAnswer());
        InvoiceNameUtils.applyInvoiceNameToRecord(invoiceRecord, payInvoiceSetting);
        invoiceRecord.setInvoiceValue(fee);
        invoiceRecord.setShId(order.getShId());
        invoiceRecord.setNote(order.getInvoiceNote());
        invoiceRecord.setStatus(0);
        invoiceRecord.setId(SequenceUtils.getLongSequence());
        invoiceRecord.setSpecialTicket(order.getSpecialTicket());
        invoiceService.addRecord(invoiceRecord);
        return invoiceRecord.getId();
    }

    protected TkPayNotify buildPayNotify(ZpLogin login, MinaPreOrderDto order) {
        String outTradeNo = payNotifyService.genOutTradeNo();
        TkPayNotify payNotify = new TkPayNotify();
        payNotify.setShId(order.getShId());
        payNotify.setOrderType(order.getOrderType());
        if (order.getExecutorId() != null) {
            payNotify.setExecutorId(order.getExecutorId());
        }
        payNotify.setOrderSn(order.getOrderSn().toString());
        payNotify.setOutTradeNo(outTradeNo);
        payNotify.setNote(order.getNote());
        if (payNotify.getPayStatus() == null) {
            payNotify.setPayStatus(-2);
        }
        payNotify.setTotalFee(order.getFee());
        payNotify.setOrderFee(order.getFee());
        payNotify.setPayType(order.getPayType() != null ? order.getPayType() : PayTypeEnum.MINA_PAY.getPayType());
        payNotify.setWxOpenId(login.getWxOpenId());
        payNotify.setMemberId(login.getMemberId());
        payNotify.setUserId(login.getUserId());
        payNotify.setBizId(order.getBizId());
        payNotifyService.saveOrUpdate(payNotify);
        return payNotify;
    }

    protected HashMap<Object, Object> transferResult(WxPayMpOrderResult payResult, String outTradeNo) {
        HashMap<Object, Object> result = Maps.newHashMap();
        result.put("appId", payResult.getAppId());
        result.put("timeStamp", payResult.getTimeStamp());
        result.put("nonceStr", payResult.getNonceStr());
        result.put("package", payResult.getPackageValue());
        result.put("signType", payResult.getSignType());
        result.put("paySign", payResult.getPaySign());
        result.put("outTradeNo", outTradeNo);
        return result;
    }

    protected Object getWxPayPreResult(String openId, BigDecimal fee, TkPayMch payMch, TkPayNotify payNotify, WxPayConfig config, String title) {
        WxPayUnifiedOrderRequest orderRequest = new WxPayUnifiedOrderRequest();
        orderRequest.setOutTradeNo(payNotify.getOutTradeNo());
        orderRequest.setAttach(payNotify.getId().toString());
        orderRequest.setBody(title);
        orderRequest.setTotalFee(fee.multiply(BigDecimal.valueOf(100)).intValue());
        orderRequest.setSpbillCreateIp("122.51.196.167");
        WxPayService payService = initWxPayConfig(openId, orderRequest, payMch, config, config.getNotifyUrl());
        WxPayMpOrderResult payResult;
        try {
            payResult = payService.createOrder(orderRequest);
        } catch (WxPayException e) {
            log.error("创建订单失败！", e);
            return ResponseUtil.fail(513, e.getErrCodeDes());
        } catch (Exception e) {
            log.error("创建订单失败！", e);
            return ResponseUtil.fail(513, e.getMessage());
        }
        return ResponseUtil.ok(transferResult(payResult, payNotify.getOutTradeNo()));
    }

    protected Object getWxPayNativePreResult(BigDecimal fee, TkPayMch payMch, TkPayNotify payNotify, WxPayConfig config, String title) {
        WxPayUnifiedOrderRequest orderRequest = new WxPayUnifiedOrderRequest();
        orderRequest.setOutTradeNo(payNotify.getOutTradeNo());
        orderRequest.setProductId(payNotify.getOutTradeNo());
        orderRequest.setAttach(payNotify.getId().toString());
        orderRequest.setBody(title);
        orderRequest.setTotalFee(fee.multiply(BigDecimal.valueOf(100)).intValue());
        orderRequest.setSpbillCreateIp("122.51.196.167");
        //这里不能设置openId,如果设置，就只能用当前openId进行扫码支付了
        WxPayService payService = initWxPayConfig(null, orderRequest, payMch, config, "");
        WxPayNativeOrderResult payResult;
        try {
            payResult = payService.createOrder(orderRequest);
        } catch (WxPayException e) {
            log.error("创建订单失败！", e);
            // 业务失败(result_code=FAIL)时 return_msg 通常为 "OK"，真正原因在 err_code_des；
            // 通信失败(return_code=FAIL)时 err_code_des 为空，回退到 return_msg
            String errMsg = StringUtils.isNotBlank(e.getErrCodeDes()) ? e.getErrCodeDes() : e.getReturnMsg();
            return ResponseUtil.fail(513, errMsg);
        } catch (Exception e) {
            log.error("创建订单失败！", e);
            return ResponseUtil.fail(513, e.getMessage());
        }
        JSONObject resObj = new JSONObject();
        resObj.put("codeUrl", payResult.getCodeUrl());
        resObj.put("outTradeNo", payNotify.getOutTradeNo());
        return ResponseUtil.ok(resObj);
    }

    protected WxPayService initWxPayConfig(String openId, WxPayUnifiedOrderRequest orderRequest, TkPayMch payMch, WxPayConfig payConfig, String notifyUrl) {
        if (CommonUtil.isNotBlank(notifyUrl)) {
            payConfig.setNotifyUrl(notifyUrl);
        }
        WxPayService payService = new WxPayServiceImpl();
        if (payMch.getType() == 2) {
            orderRequest.setSubOpenid(openId);
            payConfig.setSubAppId(payMch.getAppid());
            payConfig.setSubMchId(payMch.getMchId());
        } else {
            orderRequest.setOpenid(openId);
            payConfig.setAppId(payMch.getAppid());
            payConfig.setMchId(payMch.getMchId());
            payConfig.setMchKey(payMch.getMchKey());
        }
        payService.setConfig(payConfig);
        return payService;
    }

    @Transactional(rollbackFor = Exception.class)
    public abstract void auditOfflinePay(TkPayNotify payNotify, Integer auditStatus) throws IllegalAccessException;

    public abstract void deleteRecord(TkPayNotify notify);

    public abstract void refund(TkPayNotify notify);

    @Transactional(rollbackFor = Exception.class)
    public void doRefund(TkPayNotify notify) {
        refund(notify);
        updateRefundStatus(notify, payNotifyService, false, null);
    }

    public abstract void partRefund(XhyPayLog payLog);

    /**
     * 退款成功后更新订单退款状态与流水。
     *
     * @param isPart 报名单是否还有报名人员，false 表示整单退完，按全额退款口径收尾
     * @param payLog 本次退款已落库的流水（部分退款必传，渠道退款单号就是 payLog.id）；
     *               全额退款入口没有预建流水，传 null
     */
    protected void updateRefundStatus(TkPayNotify notify, PayNotifyService payNotifyService, boolean isPart, XhyPayLog payLog) {
        notify.setRefundStatus(isPart ? RefundStatusEnum.PART_REFUND.getStatus() : RefundStatusEnum.REFUND_SUCCESS.getStatus());
        if (!isPart) {
            //全额退款：金额、支付状态、发票按整单口径收尾
            notify.setRefundFee(notify.getTotalFee());
            notify.setPayStatus(-1);
            payNotifyService.updateInvoiceStatus(notify);
            if (payLog == null) {
                //全额退款入口（refund → doRefund）没有预建流水，退款成功后补一条
                payNotifyService.createPayLog(notify.getShId(), notify.getId(), notify.getTotalFee(), null, 1, 2);
            }
        }
        if (payLog != null && payLog.getStatus() == 0) {
            //部分退款入口已为本次退款建过流水（0=处理中），这里只置成功；
            //不能再按整单金额补一条，否则退到最后一人时同一笔钱会记两次
            payLog.setStatus(1);
            payNotifyService.updatePayLog(payLog);
        }
        notify.setRefundTime(new Date());
        notify.setUpdateTime(new Date());
        payNotifyService.updateById(notify);
    }

    /**
     * 订单类型是否支持退款
     */
    public abstract boolean supportRefund();

    /**
     * 订单类型是否支持部分退款
     */
    public abstract boolean supportPartRefund();

    /**
     * 处理对公转账到账后的逻辑
     */
    @Transactional(rollbackFor = Exception.class)
    public abstract void doAfterOfflinePayRec(TkPayNotify notify);

    public abstract void refundRefuse(TkPayNotify notify);

    public abstract List<?> getOrderDetail(TkPayNotify notify);

    public abstract Long getPaySettingSubjectId(Long orderSn);

    public Integer offlinePay(MinaPreOrderDto order, ZpLogin login, boolean checkInvoice) {
        // ===== 事务外段：只读准备 + 校验 =====
        order.setOffline(true);
        SignUpTypeEnum signUpTypeEnum = SignUpTypeEnum.getByType(order.getSignType());
        if (signUpTypeEnum != null) {
            order.setOrderType(signUpTypeEnum.getOrderType());
        }
        valid(order, login);
        Long subjectId = getPaySettingSubjectId(order.getOrderSn());
        ZpPayInvoiceSetting payInvoiceSetting = payInvoiceSettingService.getPayInvoiceSetting(order.getShId(), subjectId, order.getOrderType());
        if (checkInvoice && payInvoiceSetting != null && payInvoiceSetting.getTicketMust() != null && payInvoiceSetting.getTicketMust()) {
            AssertUtils.error(!order.getInvoice() || CollUtil.isEmpty(order.getInvoiceHeaderAnswer().getAnswers()), "发票信息必填！");
        }
        if (order.isLivePay() && payInvoiceSetting != null && !payInvoiceSetting.getLivePay()) {
            throw new ValidateException("暂不支持现场支付！");
        }
        //支付类型
        Integer payType = order.isLivePay() ? PayTypeEnum.LIVE_PAY.getPayType() : PayTypeEnum.OFFLINE_PAY.getPayType();
        order.setPayType(payType);
        // ===== 事务段：只包写（发票 / 各自业务数据 / 支付单），不含任何外部调用 =====
        Integer payNotifyId = transactionTemplate.execute(status -> {
            //校验是否有待审核的线下转账订单
//        payNotifyService.checkExistNeedAuditOfflinePay(order.getShId(), login.getUserId(), order.getOrderType(), order.getOrderSn());
            Long invoiceId = setInvoiceInfo(order, invoiceService, order.getFee(), payInvoiceSetting);
            TkPayNotify notify = doSelf(order, login);
            if (notify.getPayStatus() != null && notify.getPayStatus() == 1) {
                throw new ValidateException("订单已支付，请刷新页面查看！");
            }
            notify.setPayStatus(0);
            notify.setPayType(payType);
            notify.setPayTicket(order.getPayTicket());
            notify.setInvoiceId(invoiceId);
            notify.setDeleted(0);
            notify.setPayTime(order.isLivePay() ? null : new Date());
            payNotifyService.saveOrUpdate(notify);
            return notify.getId();
        });
        // ===== 事务外后置：对公转账审核通知（会员/管理员查询 + 模板推送移出本方法事务，避免事务内做外部调用）=====
        String payTicket = order.getPayTicket();
        if (StringUtils.isNotBlank(payTicket)) {
            // 对公转账审核通知逻辑上提至 member 域，支付核心经 SPI 触发
            offlinePayAuditNotifySpi.notifyOfflinePayAudit(order.getShId(), login.getMemberId());
        }
        return payNotifyId;
    }

    /**
     * 0元支付
     */
    public abstract void freePay(MinaPreOrderDto preOrderDto, ZpLogin login);

    /**
     * 判断当前订单是否可开票
     */
    public void curCanInvoice(TkPayNotify notify) {
    }

    /**
     * 发起退款请求
     */
    public void prePartRefund(XhyPayLog payLog, TkPayNotify notify) {
        TkPayMch payMch = payMchService.getById(notify.getPayAccountId());
        if (payMch == null) {
            throw new ValidateException("未配置支付信息，无法退款！");
        }
        if (payMch.getType() == 494) {
            HuaXiaPayUtil.partRefund(payLog, notify);
            return;
        }
        if (payMch.getType() == 5) {
            HfPayUtil.partRefund(payLog, notify, payMch.getMchId(), wxPayProperties.getPartRefundNotifyUrl());
            return;
        }
        if (payMch.getType() == 7) {
            FuiouPayUtil.partRefund(payLog, notify, payMch);
            return;
        }
        if (StringUtils.isBlank(payMch.getPayCert()) && payMch.getType() == 1) {
            throw new ValidateException("未上传支付证书，无法执行退款操作！");
        }
        if (StringUtils.isBlank(notify.getTransactionId())) {
            throw new ValidateException("未找到支付记录或非微信交易，无法退款！");
        }
        WxPayConfig payConfig = wxPayProperties.copy2Config();
        WxPayService payService = new WxPayServiceImpl();
        WxPayRefundRequest req = new WxPayRefundRequest();
        req.setTransactionId(notify.getTransactionId());
        req.setOutRefundNo(payLog.getId().toString());
        if (payMch.getType() == 1) {
            payConfig.setAppId(payMch.getAppid());
            payConfig.setMchId(payMch.getMchId());
            payConfig.setMchKey(payMch.getMchKey());
            payConfig.setKeyContent(cosClientUtils.getFileBytesFromUrl(payMch.getPayCert()));
        } else if (payMch.getType() == 2) {
            //特约商户需设置子商户号
            req.setSubMchId(payMch.getMchId());
            req.setSubAppId(payMch.getAppid());
            payConfig.setSubAppId(payMch.getAppid());
            payConfig.setSubMchId(payMch.getMchId());
            payConfig.setKeyContent(cosClientUtils.getFileBytesFromUrl(wxPayProperties.getCertUrl()));
        } else {
            String refundId = YiLingPayUtil.getPartRefundResult(payLog, notify, payMch, wxPayProperties.getPartRefundNotifyUrl());
            // 移领退款回调只带渠道退款号，靠这条关联反查我方订单号；TTL 见常量注释
            redisUtil.set(Constants.THIRD_REFUND_ID + refundId, notify.getOutTradeNo(), THIRD_REFUND_ID_TTL_SECONDS);
            return;
        }
        payService.setConfig(payConfig);
        req.setAppid(payConfig.getAppId());
        req.setMchId(payConfig.getMchId());
        req.setTotalFee(notify.getTotalFee().multiply(BigDecimal.valueOf(100)).intValue());
        req.setRefundFee(payLog.getTotalFee().multiply(BigDecimal.valueOf(100)).intValue());
        req.setNotifyUrl(wxPayProperties.getPartRefundNotifyUrl());
        WxPayRefundResult refundResult;
        try {
            refundResult = payService.refund(req);
        } catch (WxPayException e) {
            throw new ValidateException(e.getErrCodeDes());
        }
        log.info("微信退款返回信息：{}", refundResult.getReturnMsg());
    }

    @Transactional(rollbackFor = Exception.class)
    public void autoRefund(TkPayNotify payNotify) {
        if (payNotify == null) {
            return;
        }
        // ===== 事务外段：调渠道发起退款（外部 HTTP），不得放在事务内持锁等第三方 =====
        // 各渠道对「受理成功」的表达不同：华夏/富友同步返回成功时由 util 直接置 REFUND_SUCCESS；
        // 微信/移领只返回受理结果，真正的到账要等渠道回调（此时状态保持未变，由下面的事务段置「退款中」）。
        preRefund(payNotify, wxPayProperties);
        //华夏银行退款没有回调，发起成功则直接是退款成功的状态
        boolean syncSuccess = Integer.valueOf(RefundStatusEnum.REFUND_SUCCESS.getStatus()).equals(payNotify.getRefundStatus());
        // ===== 事务段：只写退款结果状态。本方法不再加 @Transactional（否则会把上面的渠道 HTTP 包回事务），
        // 且 doRefund 是自调用不会开启新事务，故必须显式用 TransactionTemplate 保证落地写库的原子性 =====
        transactionTemplate.executeWithoutResult(status -> {
            if (syncSuccess) {
                // 渠道同步成功：业务落地（refund）+ 订单状态/流水一起提交
                doRefund(payNotify);
            } else {
                //发起退款成功，改变订单状态为退款中
                payNotify.setRefundStatus(RefundStatusEnum.REFUNDING.getStatus());
                payNotify.setUpdateTime(new Date());
                payNotifyService.updateById(payNotify);
            }
        });
    }

    public void preRefund(TkPayNotify notify, WxPayProperties wxPayProperties) {
        TkPayMch payMch = payMchService.getById(notify.getPayAccountId());
        if (payMch == null) {
            throw new ValidateException("未配置支付信息，无法退款！");
        }
        if (payMch.getType() == 494) {
            HuaXiaPayUtil.refund(notify);
            return;
        }
        if (payMch.getType() == 5) {
            HfPayUtil.refund(notify, payMch.getMchId(), wxPayProperties.getRefundNotifyUrl());
            return;
        }
        if (payMch.getType() == 7) {
            FuiouPayUtil.refund(notify, payMch, wxPayProperties.getRefundNotifyUrl());
            return;
        }
        if (StringUtils.isBlank(payMch.getPayCert()) && payMch.getType() == 1) {
            throw new ValidateException("未上传支付证书，无法执行退款操作！");
        }
        if (StringUtils.isBlank(notify.getTransactionId())) {
            throw new ValidateException("未找到支付记录或非微信交易，无法退款！");
        }
        WxPayConfig payConfig = wxPayProperties.copy2Config();
        WxPayService payService = new WxPayServiceImpl();
        WxPayRefundRequest req = new WxPayRefundRequest();
        req.setTransactionId(notify.getTransactionId());
        req.setOutRefundNo(notify.getOutTradeNo());
        if (payMch.getType() == 1) {
            payConfig.setAppId(payMch.getAppid());
            payConfig.setMchId(payMch.getMchId());
            payConfig.setMchKey(payMch.getMchKey());
            payConfig.setKeyContent(cosClientUtils.getFileBytesFromUrl(payMch.getPayCert()));
        } else if (payMch.getType() == 2) {
            //特约商户需设置子商户号
            req.setSubMchId(payMch.getMchId());
            req.setSubAppId(payMch.getAppid());
            payConfig.setSubAppId(payMch.getAppid());
            payConfig.setSubMchId(payMch.getMchId());
            payConfig.setKeyContent(cosClientUtils.getFileBytesFromUrl(wxPayProperties.getCertUrl()));
        } else {
            String refundId = YiLingPayUtil.getRefundResult(notify, payMch, wxPayProperties.getRefundNotifyUrl());
            // 移领退款回调只带渠道退款号，靠这条关联反查我方订单号；TTL 见常量注释
            redisUtil.set(Constants.THIRD_REFUND_ID + refundId, notify.getOutTradeNo(), THIRD_REFUND_ID_TTL_SECONDS);
            return;
        }
        payService.setConfig(payConfig);
        req.setAppid(payConfig.getAppId());
        req.setMchId(payConfig.getMchId());
        req.setTotalFee(notify.getTotalFee().multiply(BigDecimal.valueOf(100)).intValue());
        req.setRefundFee(req.getTotalFee());
        req.setNotifyUrl(wxPayProperties.getRefundNotifyUrl());
        WxPayRefundResult refundResult;
        try {
            refundResult = payService.refund(req);
        } catch (WxPayException e) {
            throw new ValidateException(e.getErrCodeDes());
        }
        log.info("微信退款返回信息：{}", refundResult.getReturnMsg());
    }
}
