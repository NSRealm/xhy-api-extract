package com.shy.db.service;

import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.ZpCompanyContent;

import java.util.List;
import java.util.Map;

/**
 * 单位池只读查询（actor 语义）。
 */
public interface CompanyQueryService {

    XhyCompany findById(Long companyId);

    /**
     * 按单位 id + 租户查询，跨租户单位直接查不到。
     */
    XhyCompany findByIdAndShId(Long companyId, Integer shId);

    XhyCompany findById(Long companyId, boolean withContent);

    List<XhyCompany> findByIdsWithContent(List<Long> companyIds);

    Map<Long, XhyCompany> getByIds(List<Long> companyIds);

    List<XhyCompany> getListByIds(List<Long> companyIds);

    XhyCompany getExistByCompanyName(Integer shId, String companyName);

    XhyCompany getExistByCompanyNameWithId(Integer shId, String companyName, Long excludeCompanyId);

    List<XhyCompany> getByCompanyName(Integer shId, String companyName);

    List<XhyCompany> getByCompanyNameAndLimit(Integer shId, String companyName, int limit);

    XhyCompany getByAdminId(Integer shId, Long adminUserId);

    XhyCompany getAdminExist(Integer shId, Long userId);

    Map<String, Long> getIdMapByCompanyNames(Integer shId, List<String> companyNames);

    List<String> getRegionCodes(Integer shId, Boolean needPerson);

    Map<Long, ZpCompanyContent> getContentByIds(List<Long> companyIds);

    List<XhyCompany> findByAdminId(Integer shId, Long userId);

    List<Long> getCompanyIdsByAdminIds(Integer shId, List<Long> adminUserIds);

    List<XhyCompany> getCompanyListDataSource(Integer shId, String companyName);

    List<CompanyBo> nearestCompany(Integer shId, Double lng, Double lat, Integer industryId);

    List<Map<String, Object>> statCompanyDataList(Integer shId, String startDate, String endDate);

    Integer statCompanyData(Integer shId, String startDate, String endDate);

    Map<Long, List<List<FormFieldBo>>> getCompanyFields(Integer shId, Long companyId, boolean onlyShow);

    CompanyFormDto getCompanyWithFormAnswer(Long companyId);

    Map<Long, Object> bringFieldAnswersByCompanyNameOnly(Integer shId, String companyName, Long formId);
}
