package com.shy.db.process.callback;

import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.XhyProcess;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.process.pipeline.spi.BranchAuditSpi;
import com.shy.db.service.PractitionerApplyService;
import com.shy.db.service.UserApplyService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 入会/任职流程 分支审核 SPI 实现。
 *
 * @author lxl
 * @since 2026-06-16
 */
@Component
public class BranchAuditSpiImpl implements BranchAuditSpi {

    @Resource
    private UserApplyService userApplyService;
    @Resource
    private PractitionerApplyService practitionerApplyService;

    @Override
    public Integer getOfferBranchId(XhyProcess process) {
        if (process.getProcessType() == ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType()
                || process.getProcessType() == ProcessTypeEnum.PRACTITIONER_DEPART_APPLY.getType()
                || process.getProcessType() == ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType()) {
            Integer branchId = practitionerApplyService.resolveBranchId(process.getSubjectId());
            return branchId <= 0 ? null : branchId;
        }
        XhyMemberApply apply = userApplyService.getById(process.getSubjectId());
        if (apply == null) {
            return null;
        }
        boolean isOfferApply = apply.getLinkId() != null && apply.getLinkId() != 0;
        return isOfferApply ? apply.getBranchId() : apply.getOfferBranch();
    }

    @Override
    public int getBranchId(XhyProcess process) {
        if (process.getProcessType() == ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType()
                || process.getProcessType() == ProcessTypeEnum.PRACTITIONER_DEPART_APPLY.getType()
                || process.getProcessType() == ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType()) {
            return practitionerApplyService.resolveBranchId(process.getSubjectId());
        }
        XhyMemberApply apply = userApplyService.getById(process.getSubjectId());
        return apply != null && apply.getBranchId() != null ? apply.getBranchId() : 0;
    }

    @Override
    public boolean isSameBranch(XhyProcess process) {
        if (process.getProcessType() == ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType()
                || process.getProcessType() == ProcessTypeEnum.PRACTITIONER_DEPART_APPLY.getType()
                || process.getProcessType() == ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType()) {
            return false;
        }
        XhyMemberApply apply = userApplyService.getById(process.getSubjectId());
        if (apply == null) {
            return false;
        }
        return Objects.equals(apply.getOfferBranch(), apply.getBranchId());
    }

    @Override
    public Long getPractitionerCurrentCompanyId(XhyProcess process) {
        if (process.getProcessType() != ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType()
                && process.getProcessType() != ProcessTypeEnum.PRACTITIONER_DEPART_APPLY.getType()
                && process.getProcessType() != ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType()) {
            return null;
        }
        Long companyId = practitionerApplyService.resolveCurrentAuditCompany(process.getSubjectId());
        return companyId != null && companyId > 0 ? companyId : null;
    }

    @Override
    public Long getPractitionerTargetCompanyId(XhyProcess process) {
        if (process.getProcessType() != ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType()
                && process.getProcessType() != ProcessTypeEnum.PRACTITIONER_DEPART_APPLY.getType()
                && process.getProcessType() != ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType()) {
            return null;
        }
        Long companyId = practitionerApplyService.resolveTargetAuditCompany(process.getSubjectId());
        return companyId != null && companyId > 0 ? companyId : null;
    }
}
