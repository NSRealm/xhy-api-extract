package com.shy.db.handler.listColumn;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.db.spi.handler.ListColumnFormHandler;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.service.QuestionnaireService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.shy.common.enums.ListColumnTypeEnum.*;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 15:53:00
 */
@Component
public class QustionnaireListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private QuestionnaireService questionnaireService;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        return null;
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        TkQuestionnaire questionnaire = questionnaireService.getQuestionnaireDetail(subjectId.intValue());
        return Collections.singletonList(questionnaire.getFormId());
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return Arrays.asList(COLLECT_INFO,QUESTIONNAIRE,DATA_REPORT);
    }
}
