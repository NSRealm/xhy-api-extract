package com.shy.db.service;

import com.shy.db.dto.SessionMemberFeeDetail;
import com.shy.db.entity.XhyMemberApply;

import java.util.Date;
import java.util.List;

/**
 * 会员域支付编排接口（实现留在装配层 PayNotifyServiceImpl，随支付编排服务同仓）：
 * 自 PayNotifyService 剥离的会员类型方法，避免支付核心接口反向依赖会员实体（XhyMemberApply/SessionMemberFeeDetail）。
 *
 * @author lxl
 */
public interface MemberApplyPayService {

    /**
     * 会员年度会费缴纳明细
     */
    List<SessionMemberFeeDetail> getPayListByMemberId(Integer shId, Long memberId, Date startYear, Date endYear);

    /**
     * 秘书处代缴入会申请费用
     */
    void payMemberApplyByAdmin(XhyMemberApply memberApply, String payTicket);
}
