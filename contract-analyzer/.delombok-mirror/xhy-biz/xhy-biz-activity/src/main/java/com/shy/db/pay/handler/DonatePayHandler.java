package com.shy.db.pay.handler;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.entity.*;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.service.ActivityDonateService;
import com.shy.db.service.UserService;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.spi.activity.ActivityPayInfo;
import com.shy.db.spi.activity.ActivityResourceReadSpi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author lxl
 * @date 2022/2/15
 * @desc
 */
@Component
@PayHandler(type = OrderTypeEnum.DONATE)
public class DonatePayHandler extends AbstractPayHandler {

    @Autowired
    private ActivityDonateService activityDonateService;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;

    @Autowired
    private UserService userService;
    @Autowired
    private ActivityResourceReadSpi activityResourceReadSpi;

    @Override
    public TkPayNotify doSelf(MinaPreOrderDto order, ZpLogin login) {
        TkPayNotify payNotify = buildPayNotify(login, order);
        int activityId = Integer.parseInt(payNotify.getOrderSn());
        // 活动信息经本域 SPI 读取（ActivityResourceReadSpi 的 activity 域实现），不再依赖装配层 ActivityService
        ActivityPayInfo activity = activityResourceReadSpi.getActivityPayInfo(payNotify.getShId(), activityId);
        AssertUtils.error(activity == null, "未找到活动信息！");
        if (!Objects.equals(activity.getBranchId(), payNotify.getBranchId())) {
            payNotify.setBranchId(activity.getBranchId());
        }
        XhyUser user = userService.getById(login.getUserId());
        // 非会员更新个人数据 userType.getUserType().equals(UserTypeEnum.VISITOR.getUserType())
        if (login.getMemberId() == 0) {
            user.setUsername(order.getUsername());
            user.setCompanyName(order.getCompanyName());
            user.setCompanyJob(order.getCompanyJob());
            user.setUpdateTime(new Date());
            userService.updateWithFields(order.getShId(), user);
        }
        return payNotify;
    }

    @Override
    protected void valid(MinaPreOrderDto order, ZpLogin login) {
        if (login == null || login.getUserId() == 0) {
            throw new ValidateException("请先使用手机号登录！");
        }
        if (StringUtils.isBlank(order.getUsername())) {
            throw new ValidateException("请填写姓名！");
        }
    }

    @Override
    public void handlerAfterNotify(TkPayNotify payNotify) {
        XhyUser user = userService.getById(payNotify.getUserId());
        int activityId = Integer.parseInt(payNotify.getOrderSn());
        // 活动捐款的则直接添加到捐款表,回调成功改状态
        activityDonateService.addUserInfoToActivityDonate(user, payNotify);

        // 活动赞助回调时对赞助表添加记录
//        homeHeadlineService.addDonateToHeadline(shId, activityId, payNotify.getUserId(),
//                trueTotalFee.setScale(2, RoundingMode.HALF_UP).toString(), payNotify.getNote());

        //添加积分
        userPointAutoGrantService.addUserPoint(user.getShId(), payNotify.getMemberId(), payNotify.getUserId(), (long)activityId,
                UserPointEnum.DONATE);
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
        throw new UnsupportedOperationException();
    }

    @Override
    public void partRefund(XhyPayLog payLog) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean supportRefund() {
        return false;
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
