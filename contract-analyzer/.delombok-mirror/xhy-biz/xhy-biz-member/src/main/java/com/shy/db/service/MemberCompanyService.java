package com.shy.db.service;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.XhyCompany;
import com.shy.db.vo.CompanyPartyVo;
import com.shy.db.vo.IndustryMemberCompanyVo;

import java.util.List;
import java.util.Map;

public interface MemberCompanyService {

    XhyCompany getExistCompanyByBranchId(Integer shId, String companyName, Integer branchId);

    Map<String, XhyCompany> getExistCompanyMapWithMember(Integer shId, Integer branchId, List<String> companyName);

    XhyCompany getExistCompanyMemberByCompanyName(Integer shId, String companyName);

    List<XhyCompany> getExistCompanyMemberByCompanyNames(Integer shId, List<String> companyNames);

    List<XhyCompany> getCompanyMembers(Integer shId, String company, Integer orgId);

    /**
     * @param includeNonMember true 时含非会员单位，默认 false 仅会员单位
     */
    List<XhyCompany> getCompanyMembers(Integer shId, String company, Integer orgId, Boolean includeNonMember);

    List<SearchResultVO> searchCompany(Integer shId, String keyword);

    List<Long> findCompanyIdByUser(Integer shId, Long userId, Long memberId);

    Map<String, Object> getCompanyListByIndustryId(Integer shId, Integer industryId, Integer pageNum, Integer pageSize);

    List<IndustryMemberCompanyVo> getMemberCompany(Integer shId, Integer pageSize, String filterField);

    Map<String, Object> getMemberCompanyByIndustry(Integer shId, Integer industryId, Integer pageNum, Integer pageSize);

    List<IndustryMemberCompanyVo> getMemberIndustry(Integer shId);

    List<IndustryMemberCompanyVo> getIndustryCompany(Integer shId, Integer pageSize, String filterField, boolean isMember);

    Map<String, Object> getCompanyList(Integer shId, String companyName, Integer tagId, Integer page, Integer size);

    List<XhyClassification> getUsedTags(Integer mappingShId);

    List<CompanyPartyVo> statPartyNum(Integer shId);

    List<TKJob> getJobList(Integer shId);

    List<IndustryMemberCompanyVo> getJobCompany(Integer shId, Integer pageSize, String filterField);

    List<IndustryMemberCompanyVo> getRoleCompany(Integer shId, Integer pageSize, String filterField);

    Map<String, Object> getCompanyByJob(Integer shId, Integer jobId, Integer pageNum, Integer pageSize);

    Map<String, Object> getCompanyByRole(Integer shId, Integer roleCode, Integer pageNum, Integer pageSize);

    List<Long> getAdminIds(Integer shId, Long companyId);

    Map<Long, Object> bringFieldAnswers(Integer shId, Long userId, String companyName, Long formId, Long companyId, Long memberId);

    XhyCompany getCompanyByMemberId(Long memberId);
}
