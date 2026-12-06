package com.shy.db.abstracts.search.handler;

import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.ExpertService;
import com.shy.db.service.UserService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ExpertSearchHandler implements SubjectSearchHandler {

    private final ExpertService expertService;
    private final UserService userService;

    public ExpertSearchHandler(ExpertService expertService, UserService userService) {
        this.expertService = expertService;
        this.userService = userService;
    }

    @Override
    public Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds) {
        subjectIds = subjectIds.stream().distinct().collect(Collectors.toList());
        List<ExpertSimpleInfo> expertInfos = expertService.getByIds(shId, subjectIds);
        Map<Long, String> expertMap = expertInfos.stream().collect(Collectors.toMap(ExpertSimpleInfo::getId, ExpertSimpleInfo::getUsername));
        Map<Long, XhyUser> userMap = userService.getByIds(subjectIds);

        return subjectIds.stream().distinct().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(e);
            subject.setSubjectName(expertMap.getOrDefault(e, userMap.getOrDefault(e, new XhyUser()).getUsername()));
            return subject;
        }).collect(Collectors.toMap(AbstractSubject::getSubjectId, e -> e));
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
        List<ExpertSimpleInfo> expertSimpleInfos = expertService.getByUsername(shId, keyword);
        if (expertSimpleInfos == null || expertSimpleInfos.isEmpty()) {
            return new ArrayList<>();
        }

        return expertSimpleInfos.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(e.getId());
            subject.setSubjectName(e.getUsername());
            return subject;
        }).collect(Collectors.toList());
    }

    @Override
    public String getDataById(Integer shId, Long dataSourceId) {
        ZpExpertInfo expertInfo = expertService.getExpertById(dataSourceId);
        if (expertInfo == null) {
            return null;
        }
        XhyUser user = userService.getById(expertInfo.getUserId());
        return user == null ? null : user.getUsername();
    }

    @Override
    public SubjectSearchEnum searchSubject() {
        return SubjectSearchEnum.EXPERT;
    }
}
