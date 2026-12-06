package com.shy.db.service.support;

import com.shy.common.bo.TkPayNotifyBo;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.spi.order.SignUpPaySpi;
import com.shy.db.vo.SignUpByAdminVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 活动报名支付单构造支撑（signup 域）：把「按报名人与后台录入参数拼装支付单」这段纯构造逻辑集中在这里，
 * 只依赖 {@link SignUpPaySpi}（取商户订单号）与公共工具，不注入任何业务 Service。
 * <p>
 * 方法体整段搬自 {@code SignUpRegistrationServiceImpl#genActOrder}（逐字照搬），该服务的同名方法改为转发本支撑。
 * <p>
 * 目的（xhy Bean 循环依赖治理 #4049 最后一环）：{@code SignUpRequestServiceImpl#genOrder} 原先要经
 * {@code SignUpRegistrationServiceImpl} 才能拼装支付单，构成 Request→Registration 的真实依赖；
 * 该逻辑本身与两个服务都无关，抽成公共支撑后这条依赖消失（口径 ④：被多处共用的纯构造逻辑抽公共支撑类）。
 */
@Component
public class SignUpActOrderSupport {

    @Autowired
    private SignUpPaySpi signUpPaySpi;

    /**
     * 拼装活动报名支付单（支付类型按费用/直播状态判定，已支付或免费则直接置为已支付）
     * （搬自 SignUpRegistrationServiceImpl#genActOrder，逐字照搬）
     */
    public TkPayNotifyBo buildActOrder(XhySignUpUser user, Integer type, SignUpByAdminVo vo, Integer branchId) {
        TkPayNotifyBo notify = new TkPayNotifyBo();
        notify.setShId(user.getShId());
        notify.setUserId(user.getUserId());
        notify.setMemberId(user.getMemberId() == null ? 0 : user.getMemberId());
        Integer registrationStatus = user.getRegistrationStatus();
        boolean isLive = registrationStatus == 5 || registrationStatus == 6;
        if (vo.getCost().compareTo(BigDecimal.ZERO) == 0) {
            notify.setPayType(PayTypeEnum.FREE.getPayType());
        } else if (isLive) {
            notify.setPayType(PayTypeEnum.LIVE_PAY.getPayType());
        } else {
            notify.setPayType(PayTypeEnum.OFFLINE_PAY.getPayType());
        }
        //如果是已支付或者费用为0
        if (vo.getHasPayed() || vo.getCost().compareTo(BigDecimal.ZERO) == 0) {
            notify.setPayTime(new Date());
            notify.setPayStatus(1);
            notify.setPayTicket(vo.getPayTicket());
        } else {
            notify.setPayStatus(0);
        }
        notify.setOrderSn(user.getSubjectId().toString());
        notify.setOrderType(OrderTypeEnum.getOrderTypeBySignType(type));
        notify.setOutTradeNo(signUpPaySpi.genOutTradeNo());
        notify.setTotalFee(user.getCost());
        notify.setOrderFee(user.getCost());
        notify.setBranchId(branchId);
        notify.setInvoiceId(vo.getInvoiceRecord() != null ? SequenceUtils.getLongSequence() : 0);
        notify.setCreateTime(new Date());
        notify.setUpdateTime(new Date());
        return notify;
    }
}
