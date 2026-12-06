package com.shy.db.abstracts.search.handler;

import com.shy.common.vo.AbstractSubject;
import com.shy.common.enums.SubjectSearchEnum;
import com.shy.db.entity.XhyActivity;
import com.shy.db.service.ActivityService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ActivitySearchHandler implements SubjectSearchHandler {

    private final ActivityService activityService;

    public ActivitySearchHandler(ActivityService activityService) {
        this.activityService = activityService;
    }

    @Override
    public Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds) {
        List<Integer> ids = subjectIds.stream().map(Long::intValue).collect(Collectors.toList());
        List<XhyActivity> activityList = activityService.getByIds(ids);
        if (activityList == null || activityList.isEmpty()) {
            return new HashMap<>(0);
        }

        return activityList.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(Long.valueOf(e.getId()));
            subject.setSubjectName(e.getTitle());
            return subject;
        }).collect(Collectors.toMap(AbstractSubject::getSubjectId, e -> e));
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
        return new ArrayList<>(0);
    }

    @Override
    public String getDataById(Integer shId, Long dataSourceId) {
        XhyActivity activity = activityService.findById(dataSourceId.intValue());
        return activity == null ? null : activity.getTitle();
    }

    @Override
    public SubjectSearchEnum searchSubject() {
        return SubjectSearchEnum.ACTIVITY_SEARCH;
    }


}
