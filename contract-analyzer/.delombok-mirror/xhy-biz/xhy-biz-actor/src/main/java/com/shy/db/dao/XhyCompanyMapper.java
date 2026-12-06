package com.shy.db.dao;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.XhyCompany;
import com.shy.db.vo.CompanyInfoVo;
import com.shy.db.vo.CompanyPartyVo;
import com.shy.db.vo.IndustryMemberCompanyVo;
import com.shy.db.vo.SimpleCompanyInfoVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface XhyCompanyMapper extends CustomerMapper<XhyCompany> {

    Float getAverage(@Param("companyId") Long companyId);

    List<String> getRegionCodes(@Param("shId") Integer shId, @Param("needPerson") Boolean needPerson);

    XhyCompany getExistCompanyByBranchId(@Param("shId") Integer shId, @Param("companyName") String companyName, @Param("branchId") Integer branchId);

    List<XhyCompany> getExistCompanyMapWithMember(@Param("shId") Integer shId, @Param("companyNames") List<String> companyNames, @Param("branchId") Integer branchId);

    XhyCompany getExistCompanyMemberByCompanyName(@Param("shId") Integer shId, @Param("companyName") String companyName);

    List<XhyCompany> getExistCompanyMemberByCompanyNames(@Param("shId") Integer shId, @Param("companyNames") List<String> companyNames);

    /**
     * @param includeNonMember true 时查询全部单位（含非会员），默认/false 仅会员单位
     */
    List<XhyCompany> getCompanyMembers(@Param("shId") Integer shId, @Param("company") String company,
                                       @Param("orgId") Integer orgId, @Param("includeNonMember") Boolean includeNonMember);

    Set<String> getExistCompanyMembers(@Param("shId") Integer shId, @Param("branchId") Integer branchId);

    XhyPrincipal getById(@Param("id") Long id);

    List<XhyCompany> getExhibitionCompanys(@Param("shId") Integer shId, @Param("suId") Long suId, @Param("companyName") String companyName);

    void updateStaffCompanyName(@Param("shId") Integer shId, @Param("id") Long id, @Param("companyName") String companyName,
                                @Param("userForm") Long userForm, @Param("formFieldId") Long formFieldId);

    List<XhyCompany> getCompanyListWithIndustry(@Param("shId") Integer shId,
                                                @Param("industryId") Integer industryId);

    List<XhyCompany> nearestCompany(@Param("shId") Integer shId, @Param("startLng") Double startLng, @Param("endLng") Double endLng
            , @Param("startLat") Double startLat, @Param("endLat") Double endLat, @Param("industryId") Integer industryId);

    List<IndustryMemberCompanyVo> getMemberCompany(@Param("shId") Integer shId, @Param("pageSize") Integer pageSize, @Param("filterField") String filterField);

    List<SimpleCompanyInfoVo> getMemberCompanyByIndustry(@Param("shId") Integer shId, @Param("industryId") Integer industryId);

    List<IndustryMemberCompanyVo> getMemberIndustry(@Param("shId") Integer shId);

    List<IndustryMemberCompanyVo> getIndustryCompany(@Param("shId") Integer shId, @Param("pageSize") Integer pageSize,
                                                     @Param("filterField") String filterField, @Param("isMember") boolean isMember);

    List<Map<String, Object>> statCompanyDataList(@Param("shId") Integer shId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    Integer statCompanyData(@Param("shId") Integer shId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    XhyCompany getCompanyMemberByUserId(@Param("shId") Integer shId, @Param("userId") Long userId);

    List<CompanyInfoVo> getCompanyList(@Param("shId") Integer shId, @Param("companyName") String companyName, @Param("tagId") Integer tagId);

    List<XhyClassification> getUsedTags(@Param("shId") Integer mappingShId);

    List<CompanyPartyVo> statPartyNum(@Param("shId") Integer shId);

    List<IndustryMemberCompanyVo> getJobCompany(@Param("shId") Integer shId, @Param("pageSize") Integer pageSize,
                                                @Param("filterField") String filterField);

    List<IndustryMemberCompanyVo> getRoleCompany(@Param("shId") Integer shId, @Param("pageSize") Integer pageSize,
                                                 @Param("filterField") String filterField);

    List<SimpleCompanyInfoVo> getCompanyByJob(@Param("shId") Integer shId, @Param("jobId") Integer jobId);

    List<SimpleCompanyInfoVo> getCompanyByRole(@Param("shId") Integer shId, @Param("roleCode") Integer roleCode);


    void updateRegistrationCompanyName(Long companyId, String companyName, Long staticFieldId);
}
