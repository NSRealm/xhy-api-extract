package com.shy.db.multiTemplateRule.impl;

import com.shy.db.bo.MultiTypeRuleBo;
import com.shy.db.enums.CertMultiTypeEnum;
import com.shy.db.multiTemplateRule.MultiTypeRuleHandler;
import com.shy.db.multiTemplateRule.MultiTypeRuleStrategy;
import com.shy.db.service.CertTemplateService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@MultiTypeRuleHandler(type = CertMultiTypeEnum.SELF)
public class SelfRule implements MultiTypeRuleStrategy {

    @Resource
    private CertTemplateService certTemplateService;

    @Override
    public Integer getPageIds(MultiTypeRuleBo ruleBo) {
        return certTemplateService.getSelfPageIds(ruleBo.getShId(), ruleBo.getCertId(), ruleBo.getMemberCertId());
    }
}
