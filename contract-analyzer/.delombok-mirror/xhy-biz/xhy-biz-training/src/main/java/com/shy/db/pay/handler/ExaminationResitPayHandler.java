package com.shy.db.pay.handler;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.AssertUtils;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.*;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.service.ExaminationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @date 2022/2/15
 * @desc
 */
@Component
@PayHandler(type = OrderTypeEnum.EXAMINATION_RESIT)
public class ExaminationResitPayHandler extends AbstractPayHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExaminationResitPayHandler.class);
    @Autowired
    private ExaminationService examinationService;

    @Override
    public TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login) {
        TkPayNotify payNotify = buildPayNotify(login, order);
        ZpExamination examination = examinationService.getExaminationById(order.getOrderSn());
        XhyExaminationResit examinationResit = new XhyExaminationResit();
        examinationResit.setShId(payNotify.getShId());
        examinationResit.setPayId(payNotify.getId());
        examinationResit.setSignUserId(order.getSignUserId());
        examinationResit.setCreateTime(new Date());
        examinationResit.setUpdateTime(new Date());
        examinationResit.setResitTimes(examination.getFormalLimit());
        examinationService.addResit(examinationResit);
        return payNotify;
    }

    @Override
    protected void valid(MinaPreOrderDto order, ZpLogin login) {
        if (order.getSignUserId() == null) {
            throw new ValidateException("报名人信息不能为空！");
        }
        ZpExamination examination = examinationService.getExaminationBySignUserId(order.getSignUserId());
        AssertUtils.error(!examination.getResitEnable(), "考试不允许补考！");
        order.setOrderSn(examination.getId());
        AssertUtils.error(!examination.getResitEnable(), "考试不允许补考！");
        XhySignUpFee resitFee = examinationService.getResitFeeBySignUserId(order.getSignUserId());
        AssertUtils.error(resitFee == null, "未设置补考费用！");
        BigDecimal actResitFee = examinationService.getActResitFee(login, order.getSignUserId());
        AssertUtils.error(actResitFee.compareTo(order.getFee()) != 0, "补考费用错误！");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOfflinePay(TkPayNotify payNotify, Integer auditStatus) {
        payNotify.setUpdateTime(new Date());
        payNotifyService.updateById(payNotify);
    }

    @Override
    public void deleteRecord(TkPayNotify notify) {
        notify.setDeleted(1);
        payNotifyService.updateById(notify);
        examinationService.updateExaminationResitEffective(notify.getShId(), notify.getId(), false);
    }

    @Override
    public void refund(TkPayNotify notify) {
        examinationService.updateExaminationResitEffective(notify.getShId(), notify.getId(), false);
    }

    @Override
    public void partRefund(XhyPayLog payLog) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean supportRefund() {
        return true;
    }

    @Override
    public boolean supportPartRefund() {
        return false;
    }

    @Override
    public void doAfterOfflinePayRec(TkPayNotify notify) {
        examinationService.updateExaminationResitEffective(notify.getShId(), notify.getId(), true);
    }

    @Override
    public void refundRefuse(TkPayNotify notify) {
        notify.setRefundStatus(RefundStatusEnum.REFUND_REJECT.getStatus());
        payNotifyService.updateById(notify);
    }

    @Override
    public List<?> getOrderDetail(TkPayNotify notify) {
        return null;
    }

    @Override
    public Long getPaySettingSubjectId(Long orderSn) {
        return orderSn;
    }

    @Override
    public void freePay(MinaPreOrderDto preOrderDto, ZpLogin login) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void handlerAfterNotify(TkPayNotify payNotify) {
        examinationService.updateExaminationResitEffective(payNotify.getShId(), payNotify.getId(), true);
    }
}
