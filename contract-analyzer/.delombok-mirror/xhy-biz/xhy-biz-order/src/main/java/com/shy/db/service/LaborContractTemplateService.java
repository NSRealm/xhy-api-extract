package com.shy.db.service;

import com.shy.db.dto.LaborContractTemplateSaveDto;
import com.shy.db.entity.XhyLaborContractTemplate;

public interface LaborContractTemplateService {

    XhyLaborContractTemplate getByShId(Integer shId);

    XhyLaborContractTemplate save(LaborContractTemplateSaveDto saveDto);
}
