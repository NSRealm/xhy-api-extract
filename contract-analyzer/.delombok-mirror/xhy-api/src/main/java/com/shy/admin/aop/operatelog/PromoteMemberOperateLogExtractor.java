package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;

/**
 * 重新入会操作日志内容提取
 */
@Component
@Order(100)
public class PromoteMemberOperateLogExtractor extends AbstractOperateLogContentExtractor<Integer> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.PROMOTE_MEMBER);

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Integer param) {
        return String.valueOf(param);
    }
}
