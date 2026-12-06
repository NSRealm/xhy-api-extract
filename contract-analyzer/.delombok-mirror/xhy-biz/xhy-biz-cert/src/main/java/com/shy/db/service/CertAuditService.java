package com.shy.db.service;

import com.shy.db.entity.XhyCertAudit;
import com.shy.db.vo.CertAuditPageVo;

import java.util.List;
import java.util.Map;

/**
 * 证书审核配置域：按模板维护「新增审核 / 编辑审核」规则。
 * <p>
 * 职责包括：审核配置的增删改查、按 certId 与 type 读取配置。
 * 不含审核流程执行与实例状态变更（见 {@link MemberCertChangeService}）。
 */
public interface CertAuditService {

    CertAuditPageVo getList(Integer shId, Integer auditType, Integer certType, Integer page, Integer limit);

    void insertCertAudit(XhyCertAudit certAudit);

    void updateCertAudit(XhyCertAudit certAudit);

    void deleteCertAudit(Integer id);
    /**
     * @param type 1 添加证书  2 编辑证书
     */
    XhyCertAudit getByCertId(Integer shId, Integer certId, Integer type);

    /**
     * @param type 1 添加证书  2 编辑证书
     */
    List<XhyCertAudit> findByType(Integer shId, int type);

    Map<Integer,List<XhyCertAudit>> getByCertIds(Integer shId, List<Integer> certIds);
}
