package com.shy.db.process.callback;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.service.MemberCertChangeService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 证书变更审核流程回调。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class CertAuditProcessCallback implements ProcessCallbackSpi {

    @Resource
    private MemberCertChangeService memberCertChangeService;

    @Override
    public int processType() {
        return ProcessTypeEnum.CERT_AUDIT.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        memberCertChangeService.certAudit(subjectId, 1, remark);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        memberCertChangeService.certAudit(subjectId, -1, remark);
    }

    /**
     * 驳回重填：释放学时占用，重提时须重新勾选学时。
     */
    @Override
    public void onRejectToApply(Long subjectId, String remark) {
        memberCertChangeService.releaseClassHoursForChange(subjectId);
        memberCertChangeService.sendMessage(-1, remark, memberCertChangeService.getMemberCertByChangeId(subjectId));
    }

    /**
     * 流程取消：释放学时并将待审证书置为未通过，避免阻塞新申请。
     */
    @Override
    public void onCancelled(Long subjectId) {
        memberCertChangeService.cancelClassHourApply(subjectId);
    }
}
