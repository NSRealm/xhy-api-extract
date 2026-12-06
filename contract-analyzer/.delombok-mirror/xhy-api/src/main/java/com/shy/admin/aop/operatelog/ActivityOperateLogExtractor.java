package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.entity.XhyActivity;
import com.shy.db.service.ActivityService;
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
public class ActivityOperateLogExtractor extends AbstractOperateLogContentExtractor<Object> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            AdminOperateEnum.PUBLISH_ACTIVITY, AdminOperateEnum.DELETE_ACTIVITY, AdminOperateEnum.EDIT_ACTIVITY)));

    @Autowired
    private ActivityService activityService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Object param) {
        if (param instanceof Integer) {
            XhyActivity activity = activityService.findById((Integer) param);
            return activity != null ? activity.getTitle() : "";
        }
        if (param instanceof XhyActivity) return ((XhyActivity) param).getTitle();
        return "";
    }
}
