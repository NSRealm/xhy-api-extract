package com.shy.db.service.support;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.entity.XhyActivity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 活动标题只读查询支撑（xhy_activity）：只依赖 XhyActivityMapper，不注入任何 Service。
 * <p>
 * 评论标题策略 {@code ActivityCommentTitleStrategy} 原先注入胖服务 {@code ActivityService}，只为取一个 title；
 * 而 ActivityServiceImpl 反向依赖 CommentService，CommentServiceImpl 又用 List&lt;CommentTitleStrategy&gt;
 * 注入全部策略 —— 三者互注成环，靠该字段上的 @Lazy 遮蔽。改走本支撑类后策略不再依赖 ActivityService，
 * 那处 @Lazy 即可删除（xhy Bean 循环依赖治理 #4049 环2）。
 * <p>
 * 只读原始表字段，不做 {@code ActivityServiceImpl#findById} 的 legacy mina 报名字段装配
 * （{@code LegacyMinaActivitySignUpAssembler#enrichActivity} 只覆盖报名相关字段，不含 title），标题口径一致。
 */
@Component
public class ActivityTitleQuerySupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActivityTitleQuerySupport.class);
    @Autowired
    private XhyActivityMapper activityMapper;

    /**
     * 只取活动标题；活动不存在时的报错口径与 ActivityServiceImpl#findById 保持一致
     */
    public String getTitleById(Integer activityId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
        if (activity == null) {
            log.error("未找到活动信息,id:{}", activityId);
            throw new ValidateException("未找到活动信息！");
        }
        return activity.getTitle();
    }
}
