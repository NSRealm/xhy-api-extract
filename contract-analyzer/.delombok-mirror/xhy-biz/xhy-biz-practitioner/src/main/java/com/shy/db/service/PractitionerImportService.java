package com.shy.db.service;

import com.shy.db.bo.PractitionerImportBo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface PractitionerImportService {

    String getImportTemplate(Integer shId, Long practitionerType, Boolean needRegistration, Boolean isMms);

    Map<String, Object> importPreview(MultipartFile file, Integer shId, Long practitionerType, Boolean needRegistration, Long companyId) throws IOException;

    Map<String, Object> importPracticingInstitutionData(Integer shId, Long practitionerType, String impKey);

    void upsertPractitionerSubject(Integer shId, List<PractitionerImportBo> importData);
}
