package com.shy.db.service;

import com.shy.db.vo.MemberDepartRefundOrderVo;

import java.util.List;

public interface MemberDepartRefundService {

    List<MemberDepartRefundOrderVo> getOrderList(Integer shId, Integer departId);

    void departRefund(Integer shId, Integer departId, Integer payId);

    String getRecoverDisabledReason(Integer shId, Integer departId);
}
