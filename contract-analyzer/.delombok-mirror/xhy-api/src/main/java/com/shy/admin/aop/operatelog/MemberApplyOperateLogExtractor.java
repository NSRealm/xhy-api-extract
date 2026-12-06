package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.dto.MemberApplyAuditDto;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.service.UserApplyService;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 入会/入圈审核操作日志内容提取
 */
@Component
@Order(100)
public class MemberApplyOperateLogExtractor extends AbstractOperateLogContentExtractor<MemberApplyAuditDto> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.unmodifiableSet(new HashSet<>(Collections.singletonList(
            AdminOperateEnum.AUDIT_CHAMBER_APPLY)));

    @Autowired
    private UserApplyService userApplyService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, MemberApplyAuditDto param) {
        XhyMemberApply userApply = userApplyService.getById(param.getMemberApply().getId());
        return userApply != null ? userApply.getApplySubject() : "";
    }
}
