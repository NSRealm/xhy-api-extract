package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.dto.SignUpSearchDto;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 导出相关操作日志内容提取
 */
@Component
@Order(100)
public class ExportOperateLogExtractor extends AbstractOperateLogContentExtractor<Object> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            AdminOperateEnum.EXPORT_ACTIVITY_USER, AdminOperateEnum.EXPORT_USER_LIST)));

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Object param) {
        if (param instanceof SignUpSearchDto) return ((SignUpSearchDto) param).getExportTitle();
        if (param instanceof MemberSearchBo) return ((MemberSearchBo) param).getExportTitle();
        return "";
    }
}
