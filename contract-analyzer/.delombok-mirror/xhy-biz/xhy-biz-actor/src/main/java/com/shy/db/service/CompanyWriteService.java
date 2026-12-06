package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.db.entity.XhyCompany;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 单位写操作（actor 语义，实现类在 member 模块）。
 */
public interface CompanyWriteService {

    void updateWorkPlace(Long companyId, String workPlace);

    void updateCompanyName(Long companyId, String companyName);

    void insert(XhyCompany company);

    void simpleUpdate(XhyCompany company);

    void update(XhyCompany company);

    void logicDelete(Long companyId);

    void batchUpdate(Integer shId, List<CompanyFormDto> updateCompany);

    void batchInsert(Integer shId, List<CompanyFormDto> addCompany);

    void genPassword(List<XhyCompany> xhyCompanies);

    void updateInitPwd(Integer shId, String pwd);

    void resetPwd(Long companyId, String pwd);

    void updateCompanyIndustry(Integer shId, List<CompanyFormDto> companyListWithIndustry, Date now);

    void upsertCompanyInfo(CompanyFormDto companyFormDto, String op);

    void register(List<FormFieldBo> answers, Integer shId, Long userId);

    void changeCompanyAdmin(Integer shId, Long companyId, Long userId);

    Map<String, Object> importPreview(Integer shId, MultipartFile file) throws IOException;

    Map<String, Object> importCompany(String impKey, Integer shId);
}
