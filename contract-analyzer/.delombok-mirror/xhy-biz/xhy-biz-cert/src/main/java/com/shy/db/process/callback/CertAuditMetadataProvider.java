package com.shy.db.process.callback;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.MemberCertChangeService;
import com.shy.db.vo.CertAuditVo;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 证书变更审核元数据。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class CertAuditMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private MemberCertChangeService memberCertChangeService;

    @Override
    public int processType() {
        return ProcessTypeEnum.CERT_AUDIT.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        if (CollUtil.isNotEmpty(subjectIds)) {
            List<CertAuditVo> certs = memberCertChangeService.getApplySubject(shId, subjectIds);
            return certs.stream().collect(Collectors.toMap(
                    CertAuditVo::getCertChangeId,
                    e -> e.getChangeType() + "证书-" + e.getCertName(),
                    (a, b) -> a));
        }
        return java.util.Collections.emptyMap();
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        Map<String, Object> auditDetail = memberCertChangeService.getAuditDetail(
                process.getSubjectId(), process.getShId());
        ProcessApplyDigest d = detail.getApplyDigest();
        appendPermitExtras(d, "变更前·", auditDetail.get("beforePermit"));
        appendPermitExtras(d, "变更后·", auditDetail.get("afterPermit"));
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return memberCertChangeService.searchApplySubject(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的证书已经通过审核，请进入小程序查看详情。"
                : "您的证书未通过审核，请进入小程序查看详情。";
    }

    @SuppressWarnings("unchecked")
    private void appendPermitExtras(ProcessApplyDigest d, String keyPrefix, Object permitObj) {
        if (!(permitObj instanceof List)) {
            return;
        }
        List<FormFieldBo> fields = (List<FormFieldBo>) permitObj;
        if (CollUtil.isEmpty(fields)) {
            return;
        }
        for (FormFieldBo ff : fields) {
            if (ff == null) {
                continue;
            }
            String name = ff.getFieldName() != null ? ff.getFieldName() : "字段";
            String val = "";
            if (CollUtil.isNotEmpty(ff.getAnswerItems())) {
                val = ff.getAnswerItems().stream()
                        .map(FormAnswerItem::getAnswer)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining(","));
            }
            d.putExtra(keyPrefix + name, val);
        }
    }
}
