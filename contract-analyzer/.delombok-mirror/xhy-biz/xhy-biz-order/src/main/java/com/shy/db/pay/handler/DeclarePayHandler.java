package com.shy.db.pay.handler;

import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.AssertUtils;
import com.shy.common.vo.DeclareRecordVo;
import com.shy.common.client.DeclareClient;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyPayLog;
import com.shy.db.entity.ZpLogin;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.ProcessService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @date 2022/2/15
 * @desc
 */
@Component
@PayHandler(type = OrderTypeEnum.DECLARE_FEE)
public class DeclarePayHandler extends AbstractPayHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DeclarePayHandler.class);
    @Resource
    private DeclareClient declareClient;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private ProcessService processService;

    @Override
    protected void valid(MinaPreOrderDto order, ZpLogin login) {
        AssertUtils.error(order.getOrderSn() == null, "参数错误");
        DeclareRecordVo recordPayVo = declareClient.getRecordById(order.getOrderSn());
        AssertUtils.error(recordPayVo == null, "未找到申报信息");
        //根据申报记录id和缴费节点id查询支付记录
        boolean hasPaid = payNotifyService.getByShIdAndOrderType(order.getShId(), order.getOrderSn(), order.getOrderType(), null, order.getBizId()).stream().anyMatch(e -> e.getPayStatus() != null && e.getPayStatus() == 1);
        AssertUtils.error(hasPaid, "该申报已经支付过，请勿重复支付");
        //从缴费节点中获取缴费金额
        BigDecimal feeAmount = processService.getFeeAmount(order.getBizId());
        AssertUtils.error(order.getFee().compareTo(feeAmount) != 0, "支付金额错误");
    }

    @Override
    public TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login) {
        TkPayNotify notify = buildPayNotify(login, order);
        if (notify.getPayType() == 3) {
            //只有对公转账才有已支付待确认状态
            declareClient.updatePay(order.getOrderSn(), notify.getId(), 2);
        }
        return notify;
    }

    @Override
    public void handlerAfterNotify(TkPayNotify payNotify) {
        doAfterOfflinePayRec(payNotify);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOfflinePay(TkPayNotify payNotify, Integer auditStatus) {
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(TkPayNotify notify) {
        notify.setDeleted(1);
        notify.setUpdateTime(new Date());
        payNotifyService.updateById(notify);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public void refund(TkPayNotify payNotify) {
        declareClient.updatePay(Long.parseLong(payNotify.getOrderSn()), payNotify.getId(), -1);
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
        Long recordId = Long.parseLong(notify.getOrderSn());
        declareClient.updatePay(recordId, notify.getId(), 1);
        DeclareRecordVo recordPayVo = declareClient.getRecordById(Long.parseLong(notify.getOrderSn()));
        AssertUtils.error(recordPayVo == null, "未找到申报信息");
        if (recordPayVo.getProcessId() != null) {
            processApplicationService.audit(new ProcessAuditDto(recordPayVo.getProcessId(), notify.getUserId(), 1, "支付费用"));
        }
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
        DeclareRecordVo recordVo = declareClient.getRecordById(orderSn);
        return recordVo.getDeclarationId();
    }

    @Override
    public void freePay(MinaPreOrderDto preOrderDto, ZpLogin login) {
        throw new UnsupportedOperationException();
    }
}
