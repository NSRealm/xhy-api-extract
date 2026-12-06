package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.entity.TkActivityDonate;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.ActivityDonateService;
import com.shy.db.service.UserService;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 活动捐款相关操作日志内容提取
 */
@Component
@Order(100)
public class ActivityDonateOperateLogExtractor extends AbstractOperateLogContentExtractor<Object> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            AdminOperateEnum.ADD_ACTIVITY_DONATE, AdminOperateEnum.EDIT_ACTIVITY_DONATE, AdminOperateEnum.DELETE_ACTIVITY_DONATE)));

    @Autowired
    private ActivityDonateService activityDonateService;
    @Autowired
    private UserService userService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Object param) {
        if (param instanceof TkActivityDonate) return ((TkActivityDonate) param).getUsername();

        if (param instanceof Integer && operate == AdminOperateEnum.DELETE_ACTIVITY_DONATE) {
            TkActivityDonate d = activityDonateService.getById((Integer) param);
            if (d != null && d.getUserId() != null) {
                XhyUser user = userService.getById(d.getUserId());
                return user != null ? user.getUsername() : "";
            }
        }
        return "";
    }
}
