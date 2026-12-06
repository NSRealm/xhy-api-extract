package com.shy.db.service;

import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.ZpCompanyContent;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 单位主体池服务（actor 语义）：池 CRUD、单位表单、导入导出、密码等。
 * 会籍侧单位组合能力见 xhy-biz-member 模块的 MemberCompanyService。
 */
public interface CompanyService {

    XhyCompany findById(Long companyId, boolean withContent);

    List<XhyCompany> findByIds(List<Long> companyIds);

    void insert(XhyCompany company);

    void update(XhyCompany company);

    void logicDelete(Long companyId);

    void simpleUpdate(XhyCompany company);

    void batchUpdate(Integer shId, List<CompanyFormDto> companyList);

    void batchInsert(Integer shId, List<CompanyFormDto> addCompany);

    List<String> getRegionCodes(Integer shId, Boolean needPerson);

    XhyCompany getExistByCompanyName(Integer shId, String companyName);

    List<XhyCompany> getByCompanyName(Integer shId, String companyName);

    List<XhyCompany> getByCompanyNameAndLimit(Integer shId, String companyName, int limit);

    Map<Long, ZpCompanyContent> getContentByIds(List<Long> companyIds);

    List<XhyCompany> getListByIds(List<Long> companyIds);

    Map<Long, XhyCompany> getByIds(List<Long> companyIds);

    Map<String, Long> getIdMapByCompanyNames(Integer shId, List<String> companyNameKeys);

    void genPassword(List<XhyCompany> xhyCompanies);

    List<XhyCompany> findByAdminId(Integer shId, Long userId);

    XhyCompany getExistByCompanyNameWithId(Integer shId, String companyName, Long id);

    List<Long> getCompanyIdsByAdminIds(Integer shId, List<Long> adminUserIds);

    void updateInitPwd(Integer shId, String pwd);

    void resetPwd(Long companyId, String pwd);

    List<XhyCompany> getCompanyListDataSource(Integer shId, String companyName);

    List<CompanyBo> nearestCompany(Integer shId, Double lng, Double lat, Integer industryId);

    void updateCompanyIndustry(Integer shId, List<CompanyFormDto> companyListWithIndustry, Date now);

    List<Map<String, Object>> statCompanyDataList(Integer shId, String startDate, String endDate);

    Integer statCompanyData(Integer shId, String startDate, String endDate);

    Map<Long, List<List<FormFieldBo>>> getCompanyFields(Integer shId, Long companyId, boolean onlyShow);

    void upsertCompanyInfo(CompanyFormDto companyFormDto, String op);

    CompanyFormDto getCompanyWithFormAnswer(Long companyId);

    void register(List<FormFieldBo> answers, Integer shId, Long userId);

    XhyCompany getAdminExist(Integer shId, Long userId);

    Map<String, Object> importPreview(Integer shId, MultipartFile file) throws IOException;

    Map<String, Object> importCompany(String impKey, Integer shId);

    void updateWorkPlace(Long companyId, String workPlace);

    /**
     * 仅按单位名称从全局单位池带出，不做登录校验；无单位池答案时返回 null，且不含会员池。MMS 请用 MemberCompanyService#bringFieldAnswers。
     */
    Map<Long, Object> bringFieldAnswersByCompanyNameOnly(Integer shId, String companyName, Long formId);

    void changeCompanyAdmin(Integer shId, Long companyId, Long userId);

    XhyCompany getByAdminId(Integer shId, Long userId);
}
