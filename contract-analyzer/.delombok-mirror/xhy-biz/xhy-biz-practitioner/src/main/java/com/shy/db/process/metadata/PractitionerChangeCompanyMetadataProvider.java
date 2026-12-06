package com.shy.db.process.metadata;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.PractitionerApplyService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Component
public class PractitionerChangeCompanyMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private PractitionerApplyService practitionerApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return practitionerApplyService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, com.shy.common.dto.ProcessDetail detail) {
        PractitionerRegisterMetadataProvider.fillDigest(detail,
                practitionerApplyService.getPractitionerApplyDetail(process.getSubjectId(), null), "变更执业机构");
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return practitionerApplyService.searchApplySubject(shId, applySubject);
    }
}
