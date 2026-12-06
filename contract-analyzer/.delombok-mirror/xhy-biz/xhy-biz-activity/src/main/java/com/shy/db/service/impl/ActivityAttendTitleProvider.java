package com.shy.db.service.impl;

import cn.hutool.core.util.StrUtil;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.entity.XhyActivity;
import com.shy.db.spi.attend.UserAttendTitleSpi;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 活动标题 Provider（activity 域）——「我的参与」读侧（kernel）按 code 自动分派，无需反向依赖活动域 Service。
 */
@Component
public class ActivityAttendTitleProvider implements UserAttendTitleSpi {

    @Resource
    private XhyActivityMapper activityMapper;

    @Override
    public Map<Long, String> getTitleMapByIds(String code, List<Long> subjectIds, Integer shId) {
        if (subjectIds == null || subjectIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyActivity.class);
        // 与迁移前装配层查询语义一致：仅按 id 过滤，不附加删除条件
        example.or().andIn("id", subjectIds.stream().map(Long::intValue).collect(Collectors.toList()));
        return activityMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(e -> e.getId().longValue(), XhyActivity::getTitle));
    }

    @Override
    public List<Long> getSubjectIdsByTitle(String code, Integer shId, String titleKeyword) {
        if (shId == null || StrUtil.isBlank(titleKeyword)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyActivity.class);
        example.and().andEqualTo("shId", shId).andLike("title", "%" + titleKeyword + "%");
        return activityMapper.selectByExample(example).stream()
                .map(e -> e.getId().longValue())
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getSupportedCodes() {
        return Collections.singletonList("activity");
    }
}
