package com.shy.db.spi.activity;

import com.shy.db.spi.activity.TagInfoInclude;
import com.shy.db.entity.TkActivityTag;
import com.shy.db.service.ActivityTagService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ActivityTagReadSpi 适配器 —— 委托 ActivityTagService。
 * 临时放在 xhy-db 装配层，随 activity 域拆分迁入 xhy-biz-activity。
 */
@Component
public class ActivityTagReadSpiImpl implements ActivityTagReadSpi {

    @Resource
    private ActivityTagService activityTagService;

    @Override
    public void setTagInfo(List<? extends TagInfoInclude> list) {
        activityTagService.setTagInfo(list);
    }

    @Override
    public Map<Long, ActivityTagBo> getByIds(List<Long> tagIds) {
        return activityTagService.getByIds(tagIds).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> toBo(e.getValue())));
    }

    @Override
    public List<ActivityTagBo> getList(int shId, Integer type) {
        return activityTagService.getList(shId, type).stream().map(this::toBo).collect(Collectors.toList());
    }

    @Override
    public ActivityTagBo findByJobId(Integer shId, Integer jobId) {
        TkActivityTag tag = activityTagService.findByJobId(shId, jobId);
        return tag == null ? null : toBo(tag);
    }

    /** TkActivityTag 实体 -> 跨域投影 BO */
    private ActivityTagBo toBo(TkActivityTag tag) {
        ActivityTagBo bo = new ActivityTagBo();
        bo.setId(tag.getId());
        bo.setTagName(tag.getTagName());
        bo.setSortOrder(tag.getSortOrder());
        bo.setJobId(tag.getJobId());
        return bo;
    }
}
