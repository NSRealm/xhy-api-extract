package com.shy.db.noRuleStrategy.impl;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.noRuleStrategy.NoRuleHandler;
import com.shy.db.service.FormService;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
@NoRuleHandler(type = XhyNoEnum.VARIABLE, noType = {NoTypeEnum.MEMBER_NO_COMMON, NoTypeEnum.MEMBER_NO_COMPANY, NoTypeEnum.MEMBER_NO_USER})
public class VariableMemberRule extends VariableRule {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VariableMemberRule.class);
    @Resource
    private FormService formService;

    @Override
    public List<FormFieldBo> getFields(Integer shId) {
        List<PageFieldBo> memberPageFields = formService.getMemberPageFields(shId, null);
        return memberPageFields.stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
    }

    @Override
    public Long getFormId(Long subjectId, Integer shId) {
        return null;
    }
}
