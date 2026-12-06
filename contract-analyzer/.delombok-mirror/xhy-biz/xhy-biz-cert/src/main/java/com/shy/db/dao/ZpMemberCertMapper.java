package com.shy.db.dao;

import com.shy.db.bo.BatchCreateCertBo;
import com.shy.db.bo.CertSearchBo;
import com.shy.db.bo.EffectiveDefaultCertBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.vo.AuditVo;
import com.shy.db.vo.CertMapVo;
import com.shy.db.vo.MemberViewCertVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface ZpMemberCertMapper extends CustomerMapper<ZpMemberCert> {

    /** 锁定当前证书期限，防止并发延期用旧值覆盖更长权益。 */
    ZpMemberCert selectByIdForUpdate(@Param("shId") Integer shId, @Param("id") Long id);

    List<ZpMemberCert> getNoticeList(@Param("shId") Integer shId, @Param("endTime") Date endTime, @Param("expired") Boolean expired,
                                     @Param("certId") Integer certId, @Param("keyword") String keyword, @Param("type") Integer type);


    List<AuditVo> getAuditList(@Param("shId") Integer shId, @Param("certType") Integer certType, @Param("auditStatus") Integer auditStatus, @Param("searchText") String searchText);

    List<CertMapVo> getCertMap(@Param("shId") Integer shId, @Param("certId") Integer certId, @Param(("keyword")) String keyword, @Param("regionCode") String regionCode);

    List<String> getCertRepeatKeys(@Param("shId") Integer shId, @Param("certId") Integer certId,
                                   @Param("type") Integer type, @Param("isOnlyOne") Boolean isOnlyOne);

    /**
     * 待发证会员：无会员证或会员证未颁发，按会员 id 游标推进（bug 7459）
     */
    List<BatchCreateCertBo> getNoMcMembers(@Param("shId") Integer shId, @Param("lastId") Long lastId,
                                           @Param("limit") Integer limit);

    List<ZpMemberCert> getExpireTimeDifList(@Param("shId") Integer shId, @Param("certId") Integer certId);

    List<Long> getExpiredMemberCert(@Param("shId") Integer shId);

    List<ZpMemberCert> searchMemberCerts(@Param("searchBo") CertSearchBo certSearchBo);

    List<ZpMemberCert> getMemberCertByConditionAndCertIds(@Param("shId") Integer shId,
                                                          @Param("certIds") List<Integer> certIds,
                                                          @Param("conditions") List<com.shy.common.vo.SearchFieldVo> conditions,
                                                          @Param("hiddenMemberCert") List<Long> hiddenMemberCert);

    /**
     * 待发证任职：无任职证或任职证未颁发，按任职 id 游标推进（bug 7459）
     */
    List<BatchCreateCertBo> getNoMcOffers(@Param("shId") Integer shId, @Param("lastId") Long lastId,
                                          @Param("limit") Integer limit);

    /**
     * 待发证专家：无专家证或专家证未颁发，按专家 id 游标推进（bug 7459）
     */
    List<BatchCreateCertBo> getNoMcExpert(@Param("shId") Integer shId, @Param("lastId") Long lastId,
                                          @Param("limit") Integer limit);

    int getExpiredCountByBranch(@Param("shId") Integer shId, @Param("branchId") Integer branchId);

    /**
     * 统计指定默认证模板下的有效证书数量
     */
    int countEffectiveDefaultCerts(@Param("shId") Integer shId, @Param("certIds") List<Integer> certIds);

    /**
     * 游标分页查询有效默认证（含会员/任职/专家主体）
     */
    List<EffectiveDefaultCertBo> listEffectiveDefaultCerts(@Param("shId") Integer shId,
                                                           @Param("certIds") List<Integer> certIds,
                                                           @Param("lastId") Long lastId,
                                                           @Param("limit") Integer limit);

    /**
     * 批量将未颁发证书提升为已颁发
     */
    int batchPromoteAwardStatus(@Param("mcIds") List<Long> mcIds);

    /**
     * 会员视图「证书列表」（Task 4132）。
     * <p>
     * 归属只看证书所属：传 companyId 时按 {@code mc.company_id = companyId}（单位会员的「单位 / 个人」两个 tab 都走这条），
     * 传 userId 时按 {@code mc.user_id = userId AND mc.company_id IN (0, NULL)}（个人会员的「个人」tab）。
     * onlyEffective=true 时叠加「审核通过 + 已颁发 + 未作废」；false 时只保留 deleted=0，用于「另有 N 条」计数。
     * 两个分支共用 {@code memberViewCertWhere}，避免列表与计数两套条件漂移。
     */
    List<MemberViewCertVo> listMemberViewCerts(@Param("shId") Integer shId,
                                              @Param("companyId") Long companyId,
                                              @Param("userId") Long userId,
                                              @Param("certType") Integer certType,
                                              @Param("onlyEffective") Boolean onlyEffective);

    /**
     * 会员视图「证书列表」计数，筛选条件与 {@link #listMemberViewCerts} 完全一致。
     */
    int countMemberViewCerts(@Param("shId") Integer shId,
                             @Param("companyId") Long companyId,
                             @Param("userId") Long userId,
                             @Param("certType") Integer certType,
                             @Param("onlyEffective") Boolean onlyEffective);
}
