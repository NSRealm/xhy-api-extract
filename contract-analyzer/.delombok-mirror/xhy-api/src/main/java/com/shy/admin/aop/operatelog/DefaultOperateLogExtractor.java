package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.itfc.OperateLogContentExtractor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 默认操作日志提取器
 * <p>
 * 当无专属提取器匹配时使用，仅返回操作描述。
 * </p>
 */
@Component
@Order(1000)
public class DefaultOperateLogExtractor implements OperateLogContentExtractor<Object> {

    @Override
    public String extract(AdminOperateEnum operate, Object param) {
        return operate.getDesc();
    }
}
