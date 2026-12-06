package com.shy.db.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import com.shy.common.process.ProcessUserBo;
import com.shy.db.dao.XhyMemberCertChangeMapper;
import com.shy.db.entity.XhyCertAudit;
import com.shy.db.entity.XhyMemberCertChange;
import com.shy.db.entity.ZpCert;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.CertAgentQueryService;
import com.shy.db.service.CertAuditService;
import com.shy.db.service.CertTemplateService;
import com.shy.db.service.MemberCertService;
import com.shy.db.vo.CertApplyAgentItemVo;
import com.shy.db.vo.CertApplyAgentListVo;
import com.shy.db.vo.CertApplyProgressAgentItemVo;
import com.shy.db.vo.CertApplyProgressAgentListVo;
import com.shy.db.vo.CertAuditPageVo;

/**
 * AI 智能体证书域只读查询实现：可申请证书模板 + 用户名下的证书申请进度。
 * <p>
 * 口径：可申请模板只认配置了「添加证书」申请流程的配置（auditType=1），人员/企业证书都返回；
 * 是否已持有不在这里过滤，重复申请由证书申请页在提交时校验。
 * 申请进度只查尚未颁发的记录（审核中/已退回），已颁发证书的变更审核不在这里。
 */
@Service
public class CertAgentQueryServiceImpl implements CertAgentQueryService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CertAgentQueryServiceImpl.class);
    /**
     * 单次查询上限：证书申请流程是低频配置，一次取回后在内存去重/过滤；
     * 取 200 足够覆盖正常组织的证书模板数，避免分页后再合并带来的复杂度。
     */
    private static final int QUERY_LIMIT = 200;
    /**
     * 证书申请流程类型：添加证书
     */
    private static final int AUDIT_TYPE_ADD = 1;
    /**
     * 申请进度最多返回条数：助手只用于说明当前进度，历史申请不展开
     */
    private static final int MAX_APPLY_PROGRESS = 20;
    private final CertAuditService certAuditService;
    private final MemberCertService memberCertService;
    private final CertTemplateService certTemplateService;
    private final XhyMemberCertChangeMapper memberCertChangeMapper;
    private final ProcessApplicationService processApplicationService;

    @Override
    public CertApplyAgentListVo listApplicable(Integer shId) {
        CertApplyAgentListVo result = new CertApplyAgentListVo();
        if (shId == null) {
            // 无租户上下文直接返回空，避免跨租户查询
            return result;
        }
        CertAuditPageVo auditPage = certAuditService.getList(shId, AUDIT_TYPE_ADD, null, 1, QUERY_LIMIT);
        List<XhyCertAudit> audits = auditPage == null || auditPage.getList() == null ? Collections.emptyList() : auditPage.getList();
        // 同一 certId 可能因历史配置重复出现，按 certId 去重并保持后台排序（创建时间倒序）
        Map<Integer, CertApplyAgentItemVo> deduped = new LinkedHashMap<>();
        for (XhyCertAudit audit : audits) {
            Integer certId = audit.getCertId();
            if (certId == null || deduped.containsKey(certId)) {
                continue;
            }
            String certName = resolveCertName(audit);
            if (StringUtils.isBlank(certName)) {
                continue;
            }
            CertApplyAgentItemVo item = new CertApplyAgentItemVo();
            item.setCertId(certId);
            item.setCertName(certName);
            // 证书类型在 zp_cert 上（1 企业 / 2 人员）；申请流程记录本身的 type 是流程类型，不能混用
            item.setCertType(audit.getCert() == null ? null : audit.getCert().getType());
            deduped.put(certId, item);
        }
        result.setList(new ArrayList<>(deduped.values()));
        result.setCount(deduped.size());
        return result;
    }

    @Override
    public CertApplyProgressAgentListVo listCertApplies(Integer shId, Long userId) {
        CertApplyProgressAgentListVo result = new CertApplyProgressAgentListVo();
        if (shId == null || userId == null) {
            return result;
        }
        // 初次申请在审核通过前 awardStatus=0，不会出现在「我的证书」（awardStatus=1）里，需单独查询
        List<ZpMemberCert> certs = memberCertService.getPendingCertsByUserId(shId, userId);
        if (certs == null || certs.isEmpty()) {
            return result;
        }
        // 证书模板名称/类型批量回填（不在循环里逐条查库）
        List<Integer> certIds = certs.stream().map(ZpMemberCert::getCertId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, ZpCert> certMap = certIds.isEmpty() ? Collections.emptyMap() : certTemplateService.getCertByIds(certIds);
        // 最近一次申请/变更记录：changeId 用于重新提交，processId 用于查当前审核节点
        List<Long> mcIds = certs.stream().map(ZpMemberCert::getId).filter(Objects::nonNull).collect(Collectors.toList());
        List<XhyMemberCertChange> changes = mcIds.isEmpty() ? Collections.emptyList() : memberCertChangeMapper.getLastChanges(shId, mcIds);
        Map<Long, XhyMemberCertChange> changeMap = changes.stream().filter(change -> change.getMcId() != null).collect(Collectors.toMap(XhyMemberCertChange::getMcId, Function.identity(), (a, b) -> a));
        List<Long> processIds = changes.stream().map(XhyMemberCertChange::getProcessId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, ProcessUserBo> processMap = processIds.isEmpty() ? Collections.emptyMap() : processApplicationService.getCurOperateUserInfoBatch(shId, processIds);
        SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List<CertApplyProgressAgentItemVo> items = new ArrayList<>();
        for (ZpMemberCert cert : certs) {
            if (items.size() >= MAX_APPLY_PROGRESS) {
                break;
            }
            XhyMemberCertChange change = changeMap.get(cert.getId());
            ProcessUserBo process = change == null || change.getProcessId() == null ? null : processMap.get(change.getProcessId());
            ZpCert template = certMap.get(cert.getCertId());
            CertApplyProgressAgentItemVo item = new CertApplyProgressAgentItemVo();
            item.setMemberCertId(cert.getId());
            item.setCertId(cert.getCertId());
            item.setCertName(template == null ? null : template.getCertName());
            item.setCertType(template == null ? null : template.getType());
            item.setAuditStatus(cert.getAuditStatus());
            item.setAuditNode(process == null ? null : process.getNodeName());
            item.setRejectRemark(process == null ? null : process.getRejectRemark());
            item.setChangeId(change == null ? null : change.getId());
            item.setCreateTime(formatTime(cert.getCreateTime(), timeFormat));
            items.add(item);
        }
        result.setList(items);
        result.setCount(items.size());
        return result;
    }

    /**
     * 名称优先取申请流程查询出的 certName，缺失时回退证书模板自身名称
     */
    private String resolveCertName(XhyCertAudit audit) {
        if (StringUtils.isNotBlank(audit.getCertName())) {
            return audit.getCertName();
        }
        return audit.getCert() == null ? null : audit.getCert().getCertName();
    }

    /**
     * 申请时间格式化：空值返回 null，避免前端展示 null/1970
     */
    private String formatTime(Date time, SimpleDateFormat format) {
        return time == null ? null : format.format(time);
    }

    public CertAgentQueryServiceImpl(final CertAuditService certAuditService, final MemberCertService memberCertService, final CertTemplateService certTemplateService, final XhyMemberCertChangeMapper memberCertChangeMapper, final ProcessApplicationService processApplicationService) {
        this.certAuditService = certAuditService;
        this.memberCertService = memberCertService;
        this.certTemplateService = certTemplateService;
        this.memberCertChangeMapper = memberCertChangeMapper;
        this.processApplicationService = processApplicationService;
    }
}
