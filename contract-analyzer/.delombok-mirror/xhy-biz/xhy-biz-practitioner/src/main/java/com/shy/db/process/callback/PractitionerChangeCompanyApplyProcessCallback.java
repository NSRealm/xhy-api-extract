package com.shy.db.process.callback;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.service.PractitionerApplyService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class PractitionerChangeCompanyApplyProcessCallback implements ProcessCallbackSpi {

    @Resource
    private PractitionerApplyService practitionerApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        practitionerApplyService.finishApply(subjectId, 1, remark);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        practitionerApplyService.finishApply(subjectId, -1, remark);
    }
}
