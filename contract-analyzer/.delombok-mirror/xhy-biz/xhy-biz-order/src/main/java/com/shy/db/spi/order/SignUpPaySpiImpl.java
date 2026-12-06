package com.shy.db.spi.order;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.InvoiceFormAnswerBo;
import com.shy.common.bo.InvoiceRecordBo;
import com.shy.common.bo.TkPayNotifyBo;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.entity.ZpPayInvoiceSetting;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.pay.context.PayHandlerContext;
import com.shy.db.pay.util.InvoiceNameUtils;
import com.shy.db.service.InvoiceService;
import com.shy.db.service.PayInvoiceSettingService;
import com.shy.db.service.PayNotifyService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * SignUpPaySpi 适配器 —— 委托 PayNotifyService / InvoiceService / PayHandlerContext。
 * 放在 xhy-db 装配层，xhy-biz-signup 不应感知此实现。
 */
@Component
public class SignUpPaySpiImpl implements SignUpPaySpi {

    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private InvoiceService invoiceService;
    @Autowired
    private PayHandlerContext payHandlerContext;
    @Autowired
    private PayInvoiceSettingService payInvoiceSettingService;

    @Override
    public String genOutTradeNo() {
        return payNotifyService.genOutTradeNo();
    }

    @Override
    public void saveOrder(TkPayNotifyBo order) {
        TkPayNotify entity = toEntity(order);
        payNotifyService.saveOrUpdate(entity);
        // saveOrUpdate 对自增主键会回填到 entity，同步回填到投影 BO，供调用方取 pyId
        order.setId(entity.getId());
    }

    @Override
    public List<TkPayNotifyBo> batchInsertOrders(List<TkPayNotifyBo> orders) {
        List<TkPayNotify> entities = orders.stream().map(this::toEntity).collect(Collectors.toList());
        payNotifyService.batchInsertWithReturnId(entities);
        return entities.stream().map(this::toBo).collect(Collectors.toList());
    }

    @Override
    public void autoRefund(Integer pyId) {
        TkPayNotify notify = payNotifyService.getById(pyId);
        if (notify == null) {
            return;
        }
        // 取 orderType 对应 PayHandler 发起自动退款（报名相关统一走 SignUpPayHandler）
        payHandlerContext.getPayHandler(notify.getOrderType()).autoRefund(notify);
    }

    @Override
    public void initiateOrderRefund(Integer pyId) {
        TkPayNotify notify = payNotifyService.getById(pyId);
        if (notify == null) {
            return;
        }
        // 统一退款发起：幂等判断 + supportRefund 校验 + 按支付类型分流（均收口在 PayNotifyService）
        payNotifyService.initiateOrderRefund(notify);
    }

    @Override
    public void markWaitRefund(Integer pyId) {
        TkPayNotify notify = payNotifyService.getById(pyId);
        if (notify == null) {
            return;
        }
        notify.setRefundStatus(RefundStatusEnum.WAIT_REFUND.getStatus());
        notify.setRefundTime(new Date());
        notify.setUpdateTime(new Date());
        payNotifyService.updateById(notify);
    }

    @Override
    public void autoInvoice(Integer pyId) {
        if (pyId == null || pyId <= 0) {
            return;
        }
        TkPayNotify notify = payNotifyService.getById(pyId);
        payNotifyService.autoInvoice(notify);
    }

    @Override
    public void updateAddressId(Integer pyId, Integer addressId) {
        TkPayNotify notify = payNotifyService.getById(pyId);
        if (notify == null) {
            return;
        }
        notify.setAddressId(addressId);
        payNotifyService.updateById(notify);
    }

    @Override
    public void deletePayNotify(Integer pyId) {
        payNotifyService.delete(pyId);
    }

    @Override
    public void deletePayNotifies(List<Integer> pyIds) {
        payNotifyService.deleteByIds(pyIds);
    }

    @Override
    public void createInvoice(TkPayNotifyBo order, InvoiceRecordBo invoiceRecord) {
        if (order == null || invoiceRecord == null || !hasInvoiceId(order)) {
            return;
        }
        ZpPayInvoiceSetting setting = loadInvoiceSetting(order);
        invoiceService.addRecord(buildInvoiceRecord(order, invoiceRecord, setting, new Date()));
    }

    @Override
    public void batchCreateInvoices(List<TkPayNotifyBo> orders, InvoiceRecordBo invoiceRecord) {
        if (CollUtil.isEmpty(orders) || invoiceRecord == null) {
            return;
        }
        Date now = new Date();
        ZpPayInvoiceSetting setting = loadInvoiceSetting(orders.get(0));
        List<ZpInvoiceRecord> recordList = orders.stream()
                .filter(this::hasInvoiceId)
                .map(order -> buildInvoiceRecord(order, invoiceRecord, setting, now))
                .collect(Collectors.toList());
        invoiceService.batchInsert(recordList);
    }

    private ZpInvoiceRecord buildInvoiceRecord(TkPayNotifyBo order, InvoiceRecordBo invoiceRecord,
                                               ZpPayInvoiceSetting setting, Date now) {
        ZpInvoiceRecord record = new ZpInvoiceRecord();
        // 表单答案 BO 与实体类型不同，显式转换后交由 InvoiceService 保存并回填实体字段。
        BeanUtils.copyProperties(invoiceRecord, record, "invoiceHeaderAnswer", "invoiceReceiverAnswer");
        record.setShId(order.getShId());
        record.setId(order.getInvoiceId());
        record.setCreateTime(now);
        record.setUpdateTime(now);
        record.setStatus(InvoiceStatusEnum.TODO.getInvoiceStatus());
        // 金额以订单实付为准，避免代报名只传抬头、拆单时共用总额。
        record.setInvoiceValue(order.getTotalFee());
        record.setInvoiceHeaderAnswer(buildFormAnswer(invoiceRecord.getInvoiceHeaderAnswer()));
        record.setInvoiceReceiverAnswer(buildFormAnswer(invoiceRecord.getInvoiceReceiverAnswer()));
        InvoiceNameUtils.applyInvoiceNameToRecord(record, setting);
        return record;
    }

    private boolean hasInvoiceId(TkPayNotifyBo order) {
        return order.getInvoiceId() != null && order.getInvoiceId() > 0;
    }

    private ZpPayInvoiceSetting loadInvoiceSetting(TkPayNotifyBo order) {
        Long subjectId = parseSubjectId(order.getOrderSn());
        if (subjectId == null || order.getOrderType() == null || order.getShId() == null) {
            return null;
        }
        return payInvoiceSettingService.getPayInvoiceSetting(order.getShId(), subjectId, order.getOrderType());
    }

    private Long parseSubjectId(String orderSn) {
        if (StringUtils.isBlank(orderSn)) {
            return null;
        }
        try {
            return Long.valueOf(orderSn);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private XhyFormAnswer buildFormAnswer(InvoiceFormAnswerBo invoiceFormAnswer) {
        if (invoiceFormAnswer == null) {
            return null;
        }
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        // 批量开票时每张发票都使用独立答案副本，避免后续写入 recordId 时相互串改。
        List<FormFieldBo> answers = JsonUtils.jsonToList(
                JsonUtils.objectToJson(invoiceFormAnswer.getAnswers()), FormFieldBo.class);
        formAnswer.setAnswers(answers);
        return formAnswer;
    }

    @Override
    public Map<Long, Integer> getInvoiceStatuses(List<Long> invoiceIds) {
        if (CollUtil.isEmpty(invoiceIds)) {
            return new HashMap<>();
        }
        return invoiceService.getByIds(invoiceIds).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getStatus()));
    }

    /** TkPayNotify 实体 -> 跨域投影 BO */
    private TkPayNotifyBo toBo(TkPayNotify notify) {
        if (notify == null) {
            return null;
        }
        TkPayNotifyBo bo = new TkPayNotifyBo();
        bo.setId(notify.getId());
        bo.setBranchId(notify.getBranchId());
        bo.setShId(notify.getShId());
        bo.setUserId(notify.getUserId());
        bo.setMemberId(notify.getMemberId());
        bo.setOrderType(notify.getOrderType());
        bo.setOrderSn(notify.getOrderSn());
        bo.setOutTradeNo(notify.getOutTradeNo());
        bo.setTotalFee(notify.getTotalFee());
        bo.setOrderFee(notify.getOrderFee());
        bo.setPayStatus(notify.getPayStatus());
        bo.setAddressId(notify.getAddressId());
        bo.setRefundStatus(notify.getRefundStatus());
        bo.setRefundTime(notify.getRefundTime());
        bo.setPayTime(notify.getPayTime());
        bo.setPayType(notify.getPayType());
        bo.setInvoiceId(notify.getInvoiceId());
        bo.setTips(notify.getTips());
        bo.setPayTicket(notify.getPayTicket());
        bo.setCreateTime(notify.getCreateTime());
        bo.setUpdateTime(notify.getUpdateTime());
        return bo;
    }

    /** 跨域投影 BO -> TkPayNotify 实体 */
    private TkPayNotify toEntity(TkPayNotifyBo bo) {
        TkPayNotify notify = new TkPayNotify();
        notify.setId(bo.getId());
        notify.setBranchId(bo.getBranchId());
        notify.setShId(bo.getShId());
        notify.setUserId(bo.getUserId());
        notify.setMemberId(bo.getMemberId());
        notify.setOrderType(bo.getOrderType());
        notify.setOrderSn(bo.getOrderSn());
        notify.setOutTradeNo(bo.getOutTradeNo());
        notify.setTotalFee(bo.getTotalFee());
        notify.setOrderFee(bo.getOrderFee());
        notify.setPayStatus(bo.getPayStatus());
        notify.setAddressId(bo.getAddressId());
        notify.setRefundStatus(bo.getRefundStatus());
        notify.setRefundTime(bo.getRefundTime());
        notify.setPayTime(bo.getPayTime());
        notify.setPayType(bo.getPayType());
        notify.setInvoiceId(bo.getInvoiceId());
        notify.setTips(bo.getTips());
        notify.setPayTicket(bo.getPayTicket());
        notify.setCreateTime(bo.getCreateTime());
        notify.setUpdateTime(bo.getUpdateTime());
        return notify;
    }
}
