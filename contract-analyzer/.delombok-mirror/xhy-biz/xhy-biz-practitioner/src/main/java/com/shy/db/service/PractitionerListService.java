package com.shy.db.service;

import com.shy.db.dto.PractitionerSearchDto;

import java.util.Map;

public interface PractitionerListService {

    Map<String, Object> userList(PractitionerSearchDto practitionerDto);

    Map<String, Object> companyList(PractitionerSearchDto dto);

    String exportUserList(PractitionerSearchDto practitionerDto);

    String exportCompanyList(PractitionerSearchDto dto);

    String exportEvaluationList(Integer shId, Long typeId, Integer auditStatus, String keyword);
}
