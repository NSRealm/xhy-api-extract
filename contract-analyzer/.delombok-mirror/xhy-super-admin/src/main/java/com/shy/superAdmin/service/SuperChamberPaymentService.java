package com.shy.superAdmin.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dto.OrderItemDto;
import com.shy.db.eleInvoice.context.EleInvoiceHandlerContext;
import com.shy.db.eleInvoice.dto.InvoiceConfirmResult;
import com.shy.db.entity.*;
import com.shy.db.enums.*;
import com.shy.db.service.*;
import com.shy.db.vo.ChamberChargeReqVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 超管付款相关service
 * @author ：ZhaoYuhao
 * @date   ：2025/6/26 18:36
 */
@Service
public class SuperChamberPaymentService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperChamberPaymentService.class);
    @Autowired
    private OrderService orderService;
    @Autowired
    private ChamberProductChargeService chamberProductChargeService;
    @Autowired
    private InvoiceService invoiceService;
    @Autowired
    private OrderItemService orderItemService;
    @Autowired
    private EleInvoiceHandlerContext invoiceHandlerContext;
    @Autowired
    private TransactionTemplate transactionTemplate;

    /**
     * 协会缴费（产品续费、短信充值等）
     * 支持多产品：传入 productItems 时创建订单明细
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public void chamberCharge(ChamberChargeReqVo reqVo, Long optUserId, Boolean isPaid) {
        if (isPaid == null) {
            isPaid = false;
        }
        // 1、校验参数
        checkParam(reqVo);
        // 2、增加开票记录
        ZpInvoiceRecord invoiceRecord = null;
        if (reqVo.getNeedInvoice() != null && reqVo.getNeedInvoice()) {
            invoiceRecord = buildInvoiceRecord(reqVo, optUserId);
            invoiceService.addRecord(invoiceRecord);
        }
        // 3、增加订单记录
        XhyChamberOrder order = buildOrder(reqVo, optUserId, invoiceRecord == null ? null : invoiceRecord.getId(), isPaid);
        orderService.insertOrder(order);
        // 4、插入订单明细
        List<XhyChamberOrderItem> items = buildOrderItems(order.getId(), reqVo.getProductItems());
        orderItemService.insertBatch(items);
        // 5、处理额外业务逻辑
        orderService.dealBusiness(order.getId());
    }

    /**
     * 校验参数
     * @param reqVo
     */
    private void checkParam(ChamberChargeReqVo reqVo) {
        AssertUtils.error(CollUtil.isEmpty(reqVo.getProductItems()), "productItems 不能为空，请至少添加一项购买商品！");
        for (OrderItemDto dto : reqVo.getProductItems()) {
            AssertUtils.error(dto == null, "购买商品不能为空！");
            GoodsEnum goodsEnum = resolveGoodsEnum(dto);
            AssertUtils.error(goodsEnum == null, "商品类型不存在，请检查提交信息！");
            // 先校验行金额到分再汇总，避免主单与逐项舍入后的明细金额不一致。
            BigDecimal amount = dto.getChargeAmount();
            AssertUtils.error(amount == null || amount.signum() < 0 || amount.stripTrailingZeros().scale() > 2 || amount.compareTo(new BigDecimal("99999999.99")) > 0, "商品金额必须为非负数、最多两位小数且不超过99999999.99元！");
            dto.setChargeAmount(amount.setScale(2, RoundingMode.UNNECESSARY));
            checkPurchaseQuantity(dto, goodsEnum);
            if (dto.getContractExpireTime() != null) {
                // 数据库存日期范围有限，不能把前端可表达的超长年份写成溢出日期。
                Calendar expiry = Calendar.getInstance();
                expiry.setTime(dto.getContractExpireTime());
                AssertUtils.error(expiry.get(Calendar.ERA) != GregorianCalendar.AD || expiry.get(Calendar.YEAR) < 1000 || expiry.get(Calendar.YEAR) > 9999, "合同到期日期超出可保存范围！");
            }
        }
        AssertUtils.error(reqVo.getTotalAmount().compareTo(new BigDecimal("99999999.99")) > 0, "订单总金额不能超过99999999.99元！");
        //订单状态为已付款 则必填支付凭证（短信除外）
        if (Integer.valueOf(1).equals(reqVo.getPayStatus()) && StrUtil.isBlank(reqVo.getProofUrl())) {
            boolean noSms = reqVo.getProductItems().stream().anyMatch(e -> !GoodsEnum.isSmsGoods(e.getGoodsId()));
            if (noSms) {
                throw new ValidateException("支付凭证不能为空！");
            }
        }
    }

    /**
     * 根据reqvo转换订单对象
     * @return
     */
    private ZpInvoiceRecord buildInvoiceRecord(ChamberChargeReqVo reqVo, Long optUserId) {
        //获取开票公司信息
        XhyCompanyEnum companyEnum = XhyCompanyEnum.getById(reqVo.getInvoiceCompanyId());
        AssertUtils.error(companyEnum == null, "开票公司不存在，请检查提交信息！");
        ZpInvoiceRecord record = new ZpInvoiceRecord();
        record.setId(SequenceUtils.getLongSequence());
        //用0、-1当作特殊的协会id，表示是协会易公司开票给协会
        record.setShId(companyEnum.getId());
        //多产品时商品名称用"多商品明细"，单产品用具体名称
        record.setGoodsName(reqVo.getProductItems().size() > 1 ? "多商品明细" : GoodsEnum.getGoodsInfo(reqVo.getProductItems().get(0).getGoodsId()).getGoodsName());
        record.setType((byte) 2);
        record.setInvoiceValue(reqVo.getTotalAmount().setScale(2, RoundingMode.HALF_EVEN));
        record.setInvoiceOperator(optUserId.toString());
        record.setInvoiceRemark(reqVo.getRemark());
        record.setSpecialTicket(reqVo.getSpecialTicket());
        record.setStatus(InvoiceStatusEnum.TODO.getInvoiceStatus());
        //设置开票对象
        record.setInvoicingTo(InvoiceToEnum.ASSOCIATION.getKey());
        //取上一次提交发票记录 填充税号、发票抬头、注册地址、邮箱、手机号、开户行、银行账号
        orderService.buildInvoiceByLast(reqVo.getShId(), record);
        //如本次提交携带了开票参数 以本次提交的为准
        if (StrUtil.isNotBlank(reqVo.getInvoiceHeader())) {
            record.setInvoiceHeader(reqVo.getInvoiceHeader());
        }
        if (StrUtil.isNotBlank(reqVo.getTaxNumber())) {
            record.setTaxNumber(reqVo.getTaxNumber());
        }
        if (StrUtil.isNotBlank(reqVo.getMailAddress())) {
            record.setMailAddress(reqVo.getMailAddress());
        }
        if (StrUtil.isNotBlank(reqVo.getBankAccount())) {
            record.setBankAccount(reqVo.getBankAccount());
        }
        if (StrUtil.isNotBlank(reqVo.getBank())) {
            record.setBank(reqVo.getBank());
        }
        if (StrUtil.isNotBlank(reqVo.getRegisterPlace())) {
            record.setRegisterPlace(reqVo.getRegisterPlace());
        }
        if (StrUtil.isNotBlank(reqVo.getCompanyPhone())) {
            record.setCompanyPhone(reqVo.getCompanyPhone());
        }
        return record;
    }

    /**
     * 根据reqvo转换订单对象
     * @return
     */
    private XhyChamberOrder buildOrder(ChamberChargeReqVo reqVo, Long optUserId, Long invoiceRecordId, Boolean isPaid) {
        //获取第一个购买产品种类作为订单类型
        GoodsEnum firstGoodsEnum = GoodsEnum.getGoodsInfo(reqVo.getProductItems().get(0).getGoodsId());
        //构造订单对象
        XhyChamberOrder order = new XhyChamberOrder();
        order.setShId(reqVo.getShId());
        order.setAdminId(optUserId);
        order.setOrderType(firstGoodsEnum.getType());
        order.setSubjectId(reqVo.getSubjectId() != null ? reqVo.getSubjectId() : -1L);
        order.setOrderSn(String.valueOf(SequenceUtils.getLongSequence()));
        order.setPayNo(orderService.getAvailablePayNo());
        order.setNote(reqVo.getRemark());
        order.setPayStatus(isPaid ? 1 : 0);
        order.setInvoiceRecordId(invoiceRecordId);
        order.setProofUrl(reqVo.getProofUrl());
        order.setContractUrl(reqVo.getContractUrl());
        order.setPayType(PayTypeEnum.OFFLINE_PAY.getPayType());
        order.setNeedInvoice(reqVo.getNeedInvoice());
        if (reqVo.getPurchaseType() != null) {
            order.setPurchaseType(reqVo.getPurchaseType());
        } else {
            Integer purchaseType = chamberProductChargeService.resolvePurchaseTypeByFirstContractStart(reqVo.getShId());
            order.setPurchaseType(purchaseType != null ? purchaseType : 2);
        }
        order.setTotalFee(reqVo.getTotalAmount().setScale(2, RoundingMode.HALF_EVEN));
        return order;
    }

    /**
     * 构建订单明细列表（多产品）
     */
    /**
     * 根据 goodsId 解析 GoodsEnum
     */
    private GoodsEnum resolveGoodsEnum(OrderItemDto dto) {
        return dto.getGoodsId() != null ? GoodsEnum.getGoodsInfoWithNoException(dto.getGoodsId()) : null;
    }

    /**
     * 校验录入周期快照，兼容年数由服务端计算，不能信任客户端的折算值。
     */
    private void checkPurchaseQuantity(OrderItemDto dto, GoodsEnum goodsEnum) {
        boolean hasQuantity = dto.getPurchaseQuantity() != null;
        boolean hasUnit = StrUtil.isNotBlank(dto.getPurchaseUnit());
        AssertUtils.error(hasQuantity != hasUnit, "购买数量和单位必须同时填写！");
        if (hasQuantity) {
            Integer goodsId = goodsEnum.getGoodsId();
            boolean systemService = Arrays.asList(610, 620, 630, 710).contains(goodsId);
            AssertUtils.error(!systemService, "该商品不支持年/月购买周期！");
            BigDecimal quantity = dto.getPurchaseQuantity();
            String unit = dto.getPurchaseUnit().trim();
            AssertUtils.error(!"年".equals(unit) && !"月".equals(unit), "购买单位只能为年或月！");
            AssertUtils.error(quantity.signum() <= 0 || quantity.compareTo(new BigDecimal("99999999.9")) > 0, "购买数量必须大于0且不超过99999999.9！");
            if ("月".equals(unit)) {
                AssertUtils.error(quantity.stripTrailingZeros().scale() > 0, "按月购买数量必须为正整数！");
                dto.setChargeTime(quantity.divide(new BigDecimal("12"), 8, RoundingMode.HALF_EVEN));
            } else {
                // 保留既有一位小数年能力，不把步长0.5误当作只能买半年度。
                AssertUtils.error(quantity.compareTo(new BigDecimal("0.5")) < 0 || quantity.stripTrailingZeros().scale() > 1, "按年购买数量至少0.5且最多一位小数！");
                dto.setChargeTime(quantity);
            }
            dto.setPurchaseUnit(unit);
            dto.setPurchaseQuantity(quantity.setScale(1, RoundingMode.UNNECESSARY));
        }
        // 老客户端仍用原数量量纲，非法数量不再静默落为1或进入除零计算。
        BigDecimal chargeTime = dto.getChargeTime();
        AssertUtils.error(chargeTime == null || chargeTime.compareTo(new BigDecimal("0.01")) < 0 || chargeTime.compareTo(new BigDecimal("99999999.9999")) > 0, "商品数量必须大于0且在允许范围内！");
    }

    /**
     * 自定义项目名称：去空白并限制长度，避免异常长字符串
     */
    private static String trimCustomGoodsName(String goodsName) {
        if (StrUtil.isBlank(goodsName)) {
            return null;
        }
        String t = goodsName.trim();
        return t.length() > 100 ? t.substring(0, 100) : t;
    }

    private List<XhyChamberOrderItem> buildOrderItems(Integer orderId, List<OrderItemDto> productItems) {
        List<XhyChamberOrderItem> items = new ArrayList<>();
        for (OrderItemDto dto : productItems) {
            GoodsEnum goodsEnum = resolveGoodsEnum(dto);
            if (goodsEnum == null) continue;
            XhyChamberOrderItem item = new XhyChamberOrderItem();
            item.setOrderId(orderId);
            item.setGoodsId(goodsEnum.getGoodsId());
            String lineName = trimCustomGoodsName(dto.getGoodsName());
            boolean allowCustomName = GoodsEnum.ELSE.getGoodsId().equals(goodsEnum.getGoodsId()) && StrUtil.isNotBlank(lineName);
            item.setGoodsName(allowCustomName ? lineName : goodsEnum.getGoodsName());
            BigDecimal lineQty = dto.getChargeTime() != null ? dto.getChargeTime() : BigDecimal.ONE;
            item.setBuyNum(lineQty);
            // 原始录入数量单位用于展示及月开票，不能从有精度损失的兼容年数反推。
            item.setPurchaseQuantity(dto.getPurchaseQuantity());
            item.setPurchaseUnit(dto.getPurchaseUnit());
            item.setTotalFee(dto.getChargeAmount().setScale(2, RoundingMode.UNNECESSARY));
            // 明确除法精度，避免先按被除数的两位精度除法、再舍入造成二次误差。
            BigDecimal compatiblePrice = item.getTotalFee().divide(lineQty, 2, RoundingMode.HALF_EVEN);
            AssertUtils.error(compatiblePrice.compareTo(new BigDecimal("99999999.99")) > 0, "折算后的商品单价超出允许范围，请核对数量和金额！");
            item.setGoodsPrice(compatiblePrice);
            item.setCreateTime(new Date());
            item.setUpdateTime(new Date());
            item.setContractExpireTime(dto.getContractExpireTime());
            items.add(item);
        }
        return items;
    }

    /**
     * 超管 确认开票
     * @param shId
     * @param billNumber
     * @param appid
     * @param invoiceTo
     * @return
     */
    public String invoiceConfirm(Integer shId, String billNumber, String appid, Integer invoiceTo, Long optUserId) {
        // 调用三方接口确认开票：含外部 API 调用，移出 DB 事务，避免长时间占用 xhy_ele_invoice_info 行锁
        InvoiceConfirmResult confirmResult = invoiceHandlerContext.getHandler(shId).invoiceConfirm(shId, billNumber);
        // 外部调用结束后，用短事务只做 DB 回写
        return transactionTemplate.execute(status -> {
            //查询订单记录
            XhyChamberOrder order = orderService.getByPayNo(billNumber);
            AssertUtils.error(order == null, "未找到有效订单记录，请确认参数是否正确！");
            //更新发票记录
            ZpInvoiceRecord invoiceRecord = new ZpInvoiceRecord();
            invoiceRecord.setId(order.getInvoiceRecordId());
            invoiceRecord.setDownloadUrl(confirmResult.getQrCodeImageUrl());
            invoiceRecord.setInvoiceNum(confirmResult.getInvoiceNum());
            invoiceService.updateById(invoiceRecord, false);
            //增加开票操作记录
            invoiceService.saveInvoiceOperateLog(shId, invoiceRecord.getId(), Long.valueOf(order.getId()), invoiceRecord.getInvoiceValue(), invoiceRecord.getInvoiceHeader(), InvoiceOperateLogTypeEnum.INVOICE, InvoiceOperateLogStatusEnum.SUCCESS, optUserId);
            //处理开票确认后业务流程
            orderService.dealBusiness(order.getId());
            return confirmResult.getQrCodeImageUrl();
        });
    }

    /**
     * 保存发票信息
     * @param record
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveInvoiceInfo(ZpInvoiceRecord record) {
        //保存发票信息
        invoiceService.saveRecord(record, false);
        //保存付款凭证
        if (record.getOrderId() != null) {
            XhyChamberOrder order = new XhyChamberOrder();
            order.setId(record.getOrderId());
            order.setProofUrl(record.getPayTicket());
            orderService.updateOrder(order, false);
        }
    }
}
