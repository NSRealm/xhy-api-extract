package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.dto.AdminMembershipPaymentAddDto;
import com.shy.db.dto.AdminMembershipPaymentUpdateDto;
import com.shy.db.service.MemberService;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;

/**
 * 会费缴纳相关操作日志内容提取
 */
@Component
@Order(100)
public class MembershipPaymentOperateLogExtractor extends AbstractOperateLogContentExtractor<Object> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.EDIT_MEMBER_FEE);

    @Autowired
    private MemberService memberService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Object param) {
        if (param instanceof AdminMembershipPaymentAddDto) {
            return memberService.getMemberSubject(((AdminMembershipPaymentAddDto) param).getMemberId());
        }
        if (param instanceof AdminMembershipPaymentUpdateDto) {
            AdminMembershipPaymentUpdateDto update = (AdminMembershipPaymentUpdateDto) param;
            return "缴费记录ID:" + update.getId() + "，修改原因:" + update.getReason();
        }
        if (param instanceof Integer) return "缴费记录ID:" + param;
        return "";
    }
}
