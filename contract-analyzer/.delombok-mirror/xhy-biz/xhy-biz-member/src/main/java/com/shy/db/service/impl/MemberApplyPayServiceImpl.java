package com.shy.db.service.impl;

import com.shy.common.util.AssertUtils;
import com.shy.db.dao.TkPayNotifyMapper;
import com.shy.db.dto.MinaPreOrderDto;
import com.shy.db.dto.SessionMemberFeeDetail;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.XhyPayLog;
import com.shy.db.entity.ZpLogin;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.pay.context.PayHandlerContext;
import com.shy.db.pay.handler.AbstractPayHandler;
import com.shy.db.service.MemberApplyPayService;
import com.shy.db.service.PayNotifyService;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会员域支付编排实现（上提自装配层 PayNotifyServiceImpl）：
 * 会员年度会费缴纳明细查询 + 秘书处代缴入会申请费用。
 * 依赖均为 member 自域 + order 支付核心（业务→支付方向合法）。
 */
@Service
public class MemberApplyPayServiceImpl implements MemberApplyPayService {

    @Resource
    private TkPayNotifyMapper payNotifyMapper;

    @Resource
    private PayNotifyService payNotifyService;

    @Resource
    private PayHandlerContext payHandlerContext;

    @Override
    public List<SessionMemberFeeDetail> getPayListByMemberId(Integer shId, Long memberId, Date startYear, Date endYear) {
        ZPExample example = new ZPExample(TkPayNotify.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("deleted", 0)
                .andEqualTo("payStatus", 1)
                .andEqualTo("orderType", 1).andBetween("createTime", startYear, endYear);
        List<TkPayNotify> payNotifies = payNotifyMapper.selectByExample(example);
        return payNotifies.stream().map(e -> {
            SessionMemberFeeDetail detail = new SessionMemberFeeDetail();
            detail.setCreateTime(e.getCreateTime());
            detail.setPayed(e.getTotalFee());
            return detail;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payMemberApplyByAdmin(XhyMemberApply memberApply, String payTicket) {
        AssertUtils.error(memberApply == null, "未找到申请记录");
        AssertUtils.error(memberApply.getProcessId() == null, "未找到申请流程");
        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(OrderTypeEnum.MEMBER_APPLY.getOrderType());
        Integer payId = memberApply.getPayId();
        // 如果没有订单信息，需要先创建订单
        if (payId == null || payId == 0) {
            MinaPreOrderDto orderDto = MinaPreOrderDto.builder()
                    .shId(memberApply.getShId())
                    .orderType(OrderTypeEnum.MEMBER_APPLY.getOrderType())
                    .invoice(false)
                    .payYear(1)
                    .applyIds(Collections.singletonList(memberApply.getId()))
                    .payTicket(payTicket)
                    .userId(memberApply.getOpUser()).build();
            ZpLogin login = new ZpLogin();
            login.setUserId(memberApply.getOpUser());
            login.setMemberId(0L);
            payId = payHandler.offlinePay(orderDto, login, false);
        }
        TkPayNotify notify = payNotifyService.getById(payId);
        notify.setPayStatus(1);
        notify.setPayTime(new Date());
        payNotifyService.updateById(notify);
        payHandler.handlerAfterNotify(notify);
        // 添加支付流水
        XhyPayLog payLog = payNotifyService.getPayLogByPayId(notify.getShId(), notify.getId());
        if (payLog == null) {
            payNotifyService.createPayLog(notify.getShId(), notify.getId(), notify.getTotalFee(), null, 1, 1);
        }
    }
}
