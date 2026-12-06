package com.shy.db.pay.handler;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.AssertUtils;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyPayLog;
import com.shy.db.entity.ZpLogin;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.service.ActivityService;
import com.shy.db.spi.activity.ActivityPayInfo;
import com.shy.db.spi.activity.ActivityResourceReadSpi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 活动现场收款：扫活动收款码后由付款人自行输入金额，不创建报名记录、不占票种。
 * <p>与活动报名款（{@link OrderTypeEnum#ACTIVITY_FEE}）的区别：没有报名请求与票种，金额来自用户输入，
 * 因此只支持整单全额退款，且不会出现在报名列表与签到名单里。</p>
 */
@Component
@PayHandler(type = OrderTypeEnum.ACTIVITY_COLLECT)
public class ActivityCollectPayHandler extends AbstractPayHandler {

    @Autowired
    private ActivityService activityService;
    @Autowired
    private ActivityResourceReadSpi activityResourceReadSpi;

    @Override
    public TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login) {
        TkPayNotify payNotify = buildPayNotify(login, order);
        int activityId = Integer.parseInt(payNotify.getOrderSn());
        // 活动归属经 SPI 校验，并把活动所属分会带到订单上（与活动捐款同一口径）
        ActivityPayInfo activity = activityResourceReadSpi.getActivityPayInfo(payNotify.getShId(), activityId);
        AssertUtils.error(activity == null, "活动不存在或已删除，无法付款！");
        if (!Objects.equals(activity.getBranchId(), payNotify.getBranchId())) {
            payNotify.setBranchId(activity.getBranchId());
        }
        return payNotify;
    }

    @Override
    protected void valid(MinaPreOrderDto order, ZpLogin login) {
        if (login == null || login.getUserId() == 0) {
            throw new ValidateException("请先使用手机号登录！");
        }
        validFee(order.getFee());
        // orderSn 存的是活动 id；为空、非数字（旧版或伪造参数）或活动被删除时都直接拒绝（旧收款码仍可能被扫）
        if (order.getOrderSn() == null || !StringUtils.isNumeric(order.getOrderSn().toString())) {
            throw new ValidateException("活动不存在或已删除，无法付款！");
        }
        XhyActivity activity = activityService.getByIdAndShId(order.getOrderSn().intValue(), login.getShId());
        if (activity == null || (activity.getDeleted() != null && activity.getDeleted() != 0)) {
            throw new ValidateException("活动不存在或已删除，无法付款！");
        }
    }

    /**
     * 金额校验：业务侧不设上限，只要求大于 0 且最多两位小数
     */
    private void validFee(BigDecimal fee) {
        if (fee == null || fee.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidateException("请输入大于 0 的金额，最多两位小数！");
        }
        // stripTrailingZeros 后再判小数位：1.50 这类合法金额不能因为末尾 0 被判成三位小数
        if (fee.stripTrailingZeros().scale() > 2) {
            throw new ValidateException("请输入大于 0 的金额，最多两位小数！");
        }
    }

    @Override
    public void handlerAfterNotify(TkPayNotify payNotify) {
        // 现场收款不落业务表：金额、备注、开票信息都在订单上，回调后订单状态即可查询
    }

    @Override
    public void auditOfflinePay(TkPayNotify payNotify, Integer auditStatus) {

    }

    @Override
    public void deleteRecord(TkPayNotify notify) {
        notify.setDeleted(1);
        payNotifyService.updateById(notify);
    }

    @Override
    public void refund(TkPayNotify notify) {
        // 现场收款没有业务表需要回滚，退款状态由 AbstractPayHandler.doRefund 统一更新
    }

    @Override
    public void partRefund(XhyPayLog payLog) {
        // 用户自填金额没有票种可拆，只支持整单全额退款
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

    }

    @Override
    public void refundRefuse(TkPayNotify notify) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<?> getOrderDetail(TkPayNotify notify) {
        return null;
    }

    @Override
    public Long getPaySettingSubjectId(Long orderSn) {
        return 0L;
    }

    @Override
    public void freePay(MinaPreOrderDto preOrderDto, ZpLogin login) {
        throw new UnsupportedOperationException();
    }

}
