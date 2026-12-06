package com.shy.db.spi.activity;

import com.shy.common.enums.UserAttendSubjectTypeEnum;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.entity.XhyActivity;
import com.shy.db.enums.ActivityTypeEnum;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ActivitySignUpReadSpi 实现——直查 XhyActivityMapper。
 * 保留在 xhy-db 中（xhy-db 有所有域模块的依赖）。
 * <p>
 * 原先委托 {@code ActivityService}，与 ActivityServiceImpl 互注形成循环依赖；这三个查询在
 * ActivityService 里本就是 mapper 透传/薄查询，改为直查后依赖方向回到无环
 * （xhy Bean 循环依赖治理 #4049 环2）。
 */
@Component
public class ActivitySignUpReadSpiImpl implements ActivitySignUpReadSpi {

    @Autowired
    private XhyActivityMapper activityMapper;

    @Override
    public ActivitySignUpBo getSignUpInfo(Integer shId, Long activityId) {
        // 与 ActivityService.getById 等价：同为 activityMapper.selectByPrimaryKey
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);
        return toBo(activity);
    }

    @Override
    public Map<Long, ActivitySignUpBo> getSignUpInfoMap(Integer shId, Collection<Long> activityIds) {
        if (activityIds == null || activityIds.isEmpty()) {
            return Collections.emptyMap();
        }
        // 一次批量查（getByIds 按主键批量），供列表场景回填活动字段——不在调用方循环里逐个查
        List<Integer> ids = activityIds.stream()
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .distinct()
                .map(Long::intValue)
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        // 与 ActivityService.getByIds 等价：条件照搬（id IN (...)）
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andIn("id", ids);
        List<XhyActivity> activities = activityMapper.selectByExample(example);
        if (activities == null || activities.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, ActivitySignUpBo> activityMap = new HashMap<>(activities.size());
        for (XhyActivity activity : activities) {
            ActivitySignUpBo bo = toBo(activity);
            if (bo != null && bo.getId() != null) {
                activityMap.put(bo.getId(), bo);
            }
        }
        return activityMap;
    }

    @Override
    public ActivitySignUpBo getByVoteGroup(Integer shId, Long voteGroup) {
        // 与 ActivityService.getByVoteGroup 等价：条件照搬（shId + voteClassification + deleted=0）
        ZPExample example = new ZPExample(XhyActivity.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("voteClassification", voteGroup)
                .andEqualTo("deleted", 0);
        XhyActivity activity = activityMapper.selectByExampleLimitOne(example);
        if (activity == null) {
            return null;
        }
        return toBo(activity);
    }

    @Override
    public boolean exists(Integer activityId) {
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId.longValue());
        return activity != null;
    }

    private ActivitySignUpBo toBo(XhyActivity activity) {
        if (activity == null) {
            return null;
        }
        // 参与主体类型在实现侧按 activityType 映射好，报名域不感知 ActivityTypeEnum
        UserAttendSubjectTypeEnum attendType = ActivityTypeEnum.getAttendEnumByType(activity.getActivityType());
        return new ActivitySignUpBo()
                .id(activity.getId().longValue())
                .activityType(activity.getActivityType())
                .auditStatus(activity.getAuditStatus())
                .orgId(activity.getOrgId())
                .branchId(activity.getBranchId())
                .signWithCode(activity.getSignWithCode())
                .needSign(activity.getNeedSign())
                .checkIn(activity.getCheckIn())
                .title(activity.getTitle())
                .activityStartTime(activity.getActivityStartTime())
                .activityEndTime(activity.getActivityEndTime())
                .attendSubjectType(attendType == null ? null : attendType.getType());
    }
}