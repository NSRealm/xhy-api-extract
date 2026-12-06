package com.shy.db.noRuleStrategy.impl;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.db.noRuleStrategy.NoRuleHandler;
import com.shy.db.spi.no.NoRuleSubjectFormSpi;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Component
@NoRuleHandler(type = XhyNoEnum.VARIABLE, noType = NoTypeEnum.PRACTITIONER_REGISTRATION)
public class VariablePractitionerRule extends VariableRule {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VariablePractitionerRule.class);
    @Resource
    private NoRuleSubjectFormSpi noRuleSubjectFormSpi;

    @Override
    public List<FormFieldBo> getFields(Integer shId) {
        return Collections.emptyList();
    }

    @Override
    public Long getFormId(Long subjectId, Integer shId) {
        return noRuleSubjectFormSpi.getSubjectFormId(shId, NoTypeEnum.PRACTITIONER_REGISTRATION.getType(), subjectId);
    }
}
