package com.shy.db.abstracts.search.handler;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.service.PractitionerService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PractitionerCompanySearchHandler implements SubjectSearchHandler {

    @Autowired
    private PractitionerService practitionerService;

    @Override
    public Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds) {
        return new HashMap<>(0);
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
        List<PractitionerInfo> practitionerInfos = practitionerService.searchPractitionerByCompany(shId, null, null, null, keyword);
        if (CollUtil.isEmpty(practitionerInfos)) {
            return new ArrayList<>();
        }

        return practitionerInfos.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(e.getId());
            subject.setSubjectName(e.getCompanyName());
            return subject;
        }).collect(Collectors.toList());
    }

    @Override
    public String getDataById(Integer shId, Long dataSourceId) {
        return null;
    }

    @Override
    public SubjectSearchEnum searchSubject() {
        return SubjectSearchEnum.PRACTITIONER_COMPANY;
    }
}
