package com.shy.db.service;

import com.shy.db.dto.AuditDto;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.ZpMemberCert;

import java.util.List;
import java.util.Map;

/**
 * 会员证书变更与审核域（证书侧）。
 * <p>
 * 职责包括：变更记录落库、审核结果回填证书实例状态、审核详情（变更前后字段对比）、
 */
public interface MemberCertChangeService {

    List<com.shy.db.vo.CertAuditVo> getApplySubject(Integer shId, List<Long> subjectIds);

    List<Long> searchApplySubject(Integer shId, String applySubject);

    Long addMemberCertChangeRecord(Integer shId, Integer operateType, MemberCertDto certDto);

    /**
     * 驳回重提时，用最新提交内容覆盖变更记录中的待审核快照。
     */
    void updateMemberCertChangeAuditResult(Long changeId, MemberCertDto certDto);

    void certAudit(Long changeId, Integer auditStatus, String remark);

    ZpMemberCert getMemberCertByChangeId(Long changeId);

    void sendMessage(Integer auditStatus, String remark, ZpMemberCert memberCert);

    Map<String, Object> getAuditDetail(Long changeId, Integer shId);

    void releaseClassHoursForChange(Long changeId);

    /**
     * 流程取消：释放学时并将待审添加证书申请置为未通过（同一事务）。
     */
    void cancelClassHourApply(Long changeId);

    void batchAudit(List<Long> changeIds, Integer auditStatus, String rejectReason, Long userId);
}
