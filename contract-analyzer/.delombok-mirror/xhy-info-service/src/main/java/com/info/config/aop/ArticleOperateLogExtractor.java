package com.info.config.aop;

import com.info.entity.bo.XhyArticleBo;
import com.info.service.ArticleService;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 活动相关操作日志内容提取
 */
@Component
@Order(100)
public class ArticleOperateLogExtractor extends AbstractOperateLogContentExtractor<Object> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            AdminOperateEnum.DELETE_NEWS, AdminOperateEnum.AUDIT_NEWS, AdminOperateEnum.PUBLISH_NEWS,AdminOperateEnum.EDIT_NEWS)));

    @Autowired
    private ArticleService articleService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Object param) {
        String title = "";
        if (param instanceof XhyArticleBo) {
            title = ((XhyArticleBo) param).getTitle();
        }
        if (param instanceof Integer && (operate.equals(AdminOperateEnum.PUBLISH_NEWS) ||
                operate.equals(AdminOperateEnum.DELETE_NEWS))) {
            title = articleService.findById(((Integer) param)).getTitle();
        }
        return operate.getDesc() + "----" + title;
    }
}
