package com.shy.db.service;

import com.shy.db.vo.CertApplyAgentListVo;
import com.shy.db.vo.CertApplyProgressAgentListVo;

/**
 * AI 智能体证书域只读查询服务。
 * <p>
 * 与后台/小程序共用同一份「证书申请流程」配置（{@code xhy_cert_audit}），
 * 保证 AI 列表与证书申请页可打开的模板一致；只读、无事务、无外部调用。
 */
public interface CertAgentQueryService {

    /**
     * 查询当前组织可在线申请的证书模板（人员证书 + 企业证书）。
     *
     * @param shId 租户 id（由开放接口从登录上下文取，不信任客户端入参）；为空时返回空列表
     */
    CertApplyAgentListVo listApplicable(Integer shId);

    /**
     * 查询用户名下「审核中/已退回」的证书申请（尚未颁发的记录）。
     * <p>
     * 与已颁发证书列表不同：初次申请在审核通过前 awardStatus=0，不会出现在「我的证书」里，
     * 因此需要单独查询，并带出当前审核节点、退回原因与重新提交所需的 changeId。
     *
     * @param shId   租户 id（开放接口从登录用户反查）
     * @param userId 用户 id（同样由开放接口反查，不信任客户端入参）
     */
    CertApplyProgressAgentListVo listCertApplies(Integer shId, Long userId);
}
