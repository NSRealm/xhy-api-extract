package com.shy.db.service.impl;

import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.ZpCompanyContent;
import com.shy.db.service.CompanyQueryService;
import com.shy.db.service.CompanyService;
import com.shy.db.service.CompanyWriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class CompanyServiceImpl implements CompanyService {

    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private CompanyWriteService companyWriteService;

    @Override
    public XhyCompany findById(Long companyId, boolean withContent) {
        return companyQueryService.findById(companyId, withContent);
    }

    @Override
    public List<XhyCompany> findByIds(List<Long> companyIds) {
        return companyQueryService.findByIdsWithContent(companyIds);
    }

    @Override
    public void insert(XhyCompany company) {
        companyWriteService.insert(company);
    }

    @Override
    public void update(XhyCompany company) {
        companyWriteService.update(company);
    }

    @Override
    public void logicDelete(Long companyId) {
        companyWriteService.logicDelete(companyId);
    }

    @Override
    public void simpleUpdate(XhyCompany company) {
        companyWriteService.simpleUpdate(company);
    }

    @Override
    public void batchUpdate(Integer shId, List<CompanyFormDto> companyList) {
        companyWriteService.batchUpdate(shId, companyList);
    }

    @Override
    public void batchInsert(Integer shId, List<CompanyFormDto> addCompany) {
        companyWriteService.batchInsert(shId, addCompany);
    }

    @Override
    public List<String> getRegionCodes(Integer shId, Boolean needPerson) {
        return companyQueryService.getRegionCodes(shId, needPerson);
    }

    @Override
    public XhyCompany getExistByCompanyName(Integer shId, String companyName) {
        return companyQueryService.getExistByCompanyName(shId, companyName);
    }

    @Override
    public List<XhyCompany> getByCompanyName(Integer shId, String companyName) {
        return companyQueryService.getByCompanyName(shId, companyName);
    }

    @Override
    public List<XhyCompany> getByCompanyNameAndLimit(Integer shId, String companyName, int limit) {
        return companyQueryService.getByCompanyNameAndLimit(shId, companyName, limit);
    }

    @Override
    public Map<Long, ZpCompanyContent> getContentByIds(List<Long> companyIds) {
        return companyQueryService.getContentByIds(companyIds);
    }

    @Override
    public List<XhyCompany> getListByIds(List<Long> companyIds) {
        return companyQueryService.getListByIds(companyIds);
    }

    @Override
    public Map<Long, XhyCompany> getByIds(List<Long> companyIds) {
        return companyQueryService.getByIds(companyIds);
    }

    @Override
    public Map<String, Long> getIdMapByCompanyNames(Integer shId, List<String> companyNameKeys) {
        return companyQueryService.getIdMapByCompanyNames(shId, companyNameKeys);
    }

    @Override
    public void genPassword(List<XhyCompany> xhyCompanies) {
        companyWriteService.genPassword(xhyCompanies);
    }

    @Override
    public List<XhyCompany> findByAdminId(Integer shId, Long userId) {
        return companyQueryService.findByAdminId(shId, userId);
    }

    @Override
    public XhyCompany getExistByCompanyNameWithId(Integer shId, String companyName, Long id) {
        return companyQueryService.getExistByCompanyNameWithId(shId, companyName, id);
    }

    @Override
    public List<Long> getCompanyIdsByAdminIds(Integer shId, List<Long> adminUserIds) {
        return companyQueryService.getCompanyIdsByAdminIds(shId, adminUserIds);
    }

    @Override
    public void updateInitPwd(Integer shId, String pwd) {
        companyWriteService.updateInitPwd(shId, pwd);
    }

    @Override
    public void resetPwd(Long companyId, String pwd) {
        companyWriteService.resetPwd(companyId, pwd);
    }

    @Override
    public List<XhyCompany> getCompanyListDataSource(Integer shId, String companyName) {
        return companyQueryService.getCompanyListDataSource(shId, companyName);
    }

    @Override
    public List<CompanyBo> nearestCompany(Integer shId, Double lng, Double lat, Integer industryId) {
        return companyQueryService.nearestCompany(shId, lng, lat, industryId);
    }

    @Override
    public void updateCompanyIndustry(Integer shId, List<CompanyFormDto> companyListWithIndustry, Date now) {
        companyWriteService.updateCompanyIndustry(shId, companyListWithIndustry, now);
    }

    @Override
    public List<Map<String, Object>> statCompanyDataList(Integer shId, String startDate, String endDate) {
        return companyQueryService.statCompanyDataList(shId, startDate, endDate);
    }

    @Override
    public Integer statCompanyData(Integer shId, String startDate, String endDate) {
        return companyQueryService.statCompanyData(shId, startDate, endDate);
    }

    @Override
    public Map<Long, List<List<FormFieldBo>>> getCompanyFields(Integer shId, Long companyId, boolean onlyShow) {
        return companyQueryService.getCompanyFields(shId, companyId, onlyShow);
    }

    @Override
    public void upsertCompanyInfo(CompanyFormDto companyFormDto, String op) {
        companyWriteService.upsertCompanyInfo(companyFormDto, op);
    }

    @Override
    public CompanyFormDto getCompanyWithFormAnswer(Long companyId) {
        return companyQueryService.getCompanyWithFormAnswer(companyId);
    }

    @Override
    public void register(List<FormFieldBo> answers, Integer shId, Long userId) {
        companyWriteService.register(answers, shId, userId);
    }

    @Override
    public XhyCompany getAdminExist(Integer shId, Long userId) {
        return companyQueryService.getAdminExist(shId, userId);
    }

    @Override
    public Map<String, Object> importPreview(Integer shId, MultipartFile file) throws IOException {
        return companyWriteService.importPreview(shId, file);
    }

    @Override
    public Map<String, Object> importCompany(String impKey, Integer shId) {
        return companyWriteService.importCompany(impKey, shId);
    }

    @Override
    public void updateWorkPlace(Long companyId, String workPlace) {
        companyWriteService.updateWorkPlace(companyId, workPlace);
    }

    @Override
    public Map<Long, Object> bringFieldAnswersByCompanyNameOnly(Integer shId, String companyName, Long formId) {
        return companyQueryService.bringFieldAnswersByCompanyNameOnly(shId, companyName, formId);
    }

    @Override
    public void changeCompanyAdmin(Integer shId, Long companyId, Long userId) {
        companyWriteService.changeCompanyAdmin(shId, companyId, userId);
    }

    @Override
    public XhyCompany getByAdminId(Integer shId, Long userId) {
        return companyQueryService.getByAdminId(shId, userId);
    }
}
