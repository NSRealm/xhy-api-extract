package com.shy.db.service;

import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.CertSearchBo;
import com.shy.db.dto.CertDetail;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.vo.MemberViewCertDetailVo;

import java.util.List;
import java.util.Map;

/**
 * 会员证书查询域：只读查询、列表与详情组装。
 * <p>
 * 职责包括：证书详情、审核列表、条件搜索、管理端/小程序分页列表、
 * 不含实例写操作（见 {@link MemberCertService}）。
 */
public interface MemberCertQueryService {

    CertDetail getCertDetail(Long memberCertId, Long myUserId, boolean hiddenField);

    /**
     * 按当前租户查询会员证书详情；shId 非空时只返回属于该租户的证书。
     */
    CertDetail getCertDetail(Long memberCertId, Integer shId, Long myUserId, boolean hiddenField);

    String getRejectReason(Integer shId, Long memberCertId);

    List<XhyFormField> getCertAuditFields(Integer shId, Integer certId, Integer type, Long mcId);

    Map<String, Object> searchMemberCerts(CertSearchBo certSearchBo);

    Map<String, Object> getMemberCerts(Integer shId, Long companyId, Integer certType, Long userId,
                                       String certName, Integer page, Integer size);

    Map<String, Object> getMemberCertByUserId(Long userId, Long companyId, Integer certType, Integer page, Integer size,
                                              String certName, String certNo, String username, Integer certId, Boolean withField);

    List<ZpMemberCert> getMemberCertByConditionAndCertIds(Integer shId, List<Integer> certIds, List<SearchFieldVo> conditions, List<Long> hiddenMemberCert);

    List<ZpMemberCert> searchCert(String certNo, String idCard, Integer shId, String companyName, String username, Integer searchType, Integer certId);

    Map<String, Object> getAuditList(Integer shId, Integer certType, Integer page, Integer size, Integer auditStatus, String searchText);

    List<Long> getHiddenMemberCert(Integer shId, Integer certId);

    Map<String, Object> searchCertByCondition(Integer shId, List<SearchFieldVo> conditions, Integer certId, Integer page, Integer size);

    Map<String, Object> searchByClassification(Integer shId, List<SearchFieldVo> conditions, Long subjectId, Integer page, Integer size, Integer certId);

    Map<String, Object> searchCertByConditionReturnFields(Integer shId, List<SearchFieldVo> conditions, Long subjectId, Integer page, Integer size, boolean canAllEmpty);

    /**
     * 会员视图「证书列表」（Task 4132）：按证书所属分「单位 / 个人」两个 tab 分页返回。
     * <p>
     * 单位会员的两个 tab 都按 {@code mc.company_id = 会员 companyId} 取；个人会员只有「个人」tab，
     * 按 {@code mc.user_id = 会员 userId} 且 {@code mc.company_id} 为空取。不做在职员工并集。
     *
     * @param certType 1 单位 / 2 个人
     * @return list / total / certType / tabs（page=1 时，page>1 为 null）
     */
    Map<String, Object> getMemberViewCerts(Integer shId, Long memberId, Integer certType, Integer page, Integer size);

    /**
     * 会员视图「证书列表」只读详情（Task 4132）：归属判断与列表同一套，已下线 / 已过期可以看。
     * <p>
     * 不在可见范围、跨协会、已删除、未审核通过、未颁发、已作废统一抛「该证书不存在！」。
     */
    MemberViewCertDetailVo getMemberViewCertDetail(Integer shId, Long memberId, Long memberCertId);
}
