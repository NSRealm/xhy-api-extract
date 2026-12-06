package com.shy.db.pay.handler;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyPayLog;
import com.shy.db.entity.XhyShipAddress;
import com.shy.db.entity.ZpLogin;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.service.CertService;
import com.shy.db.service.ShipAddressService;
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
@PayHandler(type = OrderTypeEnum.CERT_APPLY)
public class CertApplyPayHandler extends AbstractPayHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CertApplyPayHandler.class);
    @Autowired
    private CertService certService;
    @Autowired
    private ShipAddressService shipAddressService;

    @Override
    public TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login) {
        TkPayNotify notify = buildPayNotify(login, order);
        XhyShipAddress address = order.getAddress();
        shipAddressService.addOrUpdate(order.getAddress(), order.getUserId(), order.getShId());
        certService.addApplyRecord(notify.getShId(), order.getMcId(), notify.getUserId(), address.getId(), notify.getId());
        return notify;
    }

    @Override
    protected void valid(MinaPreOrderDto order, ZpLogin login) {
        if (order.getAddress() == null) {
            throw new ValidateException("收件人信息不能为空！");
        }
        if (order.getMcId() == null) {
            throw new ValidateException("mcId can\'t be null!");
        }
        BigDecimal fee = certService.getMemberCertFee(order.getMcId());
        if (fee.compareTo(BigDecimal.ZERO) == 0) {
            throw new ValidateException("证书费用为0，无需申领！");
        }
        order.setFee(fee);
    }

    @Override
    public void auditOfflinePay(TkPayNotify payNotify, Integer auditStatus) {
        payNotify.setUpdateTime(new Date());
        payNotifyService.updateById(payNotify);
        if (auditStatus == 1) {
            certService.updateApplyEffective(payNotify.getShId(), payNotify.getId(), true);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(TkPayNotify notify) {
        notify.setDeleted(1);
        payNotifyService.updateById(notify);
        certService.deleteApplyRecord(notify.getShId(), notify.getId());
    }

    @Override
    public void refund(TkPayNotify notify) {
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
        auditOfflinePay(notify, 1);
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
        certService.updateApplyEffective(payNotify.getShId(), payNotify.getId(), true);
    }
}
