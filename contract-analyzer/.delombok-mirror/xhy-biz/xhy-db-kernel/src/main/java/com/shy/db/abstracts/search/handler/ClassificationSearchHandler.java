package com.shy.db.abstracts.search.handler;

import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.ClassificationService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ClassificationSearchHandler implements SubjectSearchHandler {

    @Autowired
    private ClassificationService classificationService;

    @Override
    public Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds) {
        return null;
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
        return new ArrayList<>();
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword, Integer subType) {
        List<XhyClassification> classifications = classificationService.getListByType(shId, subType, true);
        return classifications.stream().map(e -> {
            AbstractSubject abstractSubject = new AbstractSubject();
            abstractSubject.setSubjectId(e.getId().longValue());
            abstractSubject.setSubjectName(e.getTagName());
            return abstractSubject;
        }).collect(Collectors.toList());
    }

    @Override
    public String getDataById(Integer shId, Long dataSourceId) {
        return null;
    }

    @Override
    public SubjectSearchEnum searchSubject() {
        return SubjectSearchEnum.CLASSIFICATION_SEARCH;
    }
}
