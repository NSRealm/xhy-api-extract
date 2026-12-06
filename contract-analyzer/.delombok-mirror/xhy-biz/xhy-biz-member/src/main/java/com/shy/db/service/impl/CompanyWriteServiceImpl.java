package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.common.auth.AuthContext;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.enums.OpEnum;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.AESUtil;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.TencentGeoUtil;
import com.shy.db.dao.XhyCompanyMapper;
import com.shy.db.dao.ZpCompanyContentMapper;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.ZpCompanyContent;
import com.shy.db.entity.ZpMemberIndustry;
import com.shy.db.service.CompanyQueryService;
import com.shy.db.service.support.CompanyPoolFormSupport;
import com.shy.db.service.CompanyWriteService;
import com.shy.db.service.UserIndustryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CompanyWriteServiceImpl implements CompanyWriteService {

    @Autowired
    private XhyCompanyMapper companyMapper;
    @Autowired
    private ZpCompanyContentMapper companyContentMapper;
    @Autowired
    private CompanyPoolFormSupport companyPoolFormSupport;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private UserIndustryService userIndustryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWorkPlace(Long companyId, String workPlace) {
        XhyCompany company = new XhyCompany();
        company.setWorkPlace(workPlace);
        applyGeo(company, false);
        company.setId(companyId);
        company.setUpdateTime(new Date());
        companyMapper.updateByPrimaryKeySelective(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCompanyName(Long companyId, String companyName) {
        XhyCompany company = new XhyCompany();
        company.setId(companyId);
        company.setCompanyName(companyName);
        company.setUpdateTime(new Date());
        companyMapper.updateByPrimaryKeySelective(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(XhyCompany company) {
        applyGeo(company, true);
        companyMapper.insertSelective(company);
        ZpCompanyContent companyContent = new ZpCompanyContent();
        BeanUtils.copyProperties(company, companyContent);
        companyContentMapper.insertSelective(companyContent);
        if (StrUtil.isBlank(company.getPassword())) {
            companyPoolFormSupport.initCompanyPassword(company.getShId(), company.getId());
        }
        if (company.getIndustryIds() != null) {
            userIndustryService.updateOrInsertUserIndustry(company.getShId(), company.getIndustryIds(), company.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void simpleUpdate(XhyCompany company) {
        companyMapper.updateByPrimaryKeySelective(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(XhyCompany company) {
        if (company == null || company.getId() == null) {
            throw new ValidateException("数据异常!");
        }
        XhyCompany old = companyMapper.selectByPrimaryKey(company.getId());
        applyGeo(company, true);
        company.setUpdateTime(new Date());
        ZpCompanyContent companyContent = new ZpCompanyContent();
        BeanUtils.copyProperties(company, companyContent);
        companyContent.setShId(old.getShId());
        ZpCompanyContent content = companyContentMapper.selectByPrimaryKey(companyContent.getId());
        if (content == null) {
            companyContentMapper.insertSelective(companyContent);
        } else {
            companyContent.setDeleted(false);
            companyContentMapper.updateByPrimaryKeySelective(companyContent);
        }
        companyMapper.updateByPrimaryKeySelective(company);
        if (company.getIndustryIds() != null) {
            userIndustryService.updateOrInsertUserIndustry(company.getShId(), company.getIndustryIds(), company.getId());
        }
        companyPoolFormSupport.syncOnCompanyNameChange(old, company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logicDelete(Long companyId) {
        companyMapper.logicDeleteById(companyId);
        companyContentMapper.logicDeleteById(companyId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdate(Integer shId, List<CompanyFormDto> updateCompany) {
        if (updateCompany.isEmpty()) {
            return;
        }
        Date now = new Date();
        List<XhyCompany> companyList = updateCompany.stream().map(e -> {
            XhyCompany company = new XhyCompany();
            BeanUtils.copyProperties(e, company);
            company.setId(e.getCompanyId());
            company.setCreateTime(now);
            company.setUpdateTime(now);
            applyGeo(company, true);
            return company;
        }).collect(Collectors.toList());
        companyMapper.batchUpdateSelective(companyList);
        List<ZpCompanyContent> contentList = updateCompany.stream().map(e -> {
            ZpCompanyContent content = new ZpCompanyContent();
            BeanUtils.copyProperties(e, content);
            content.setId(e.getCompanyId());
            return content;
        }).collect(Collectors.toList());
        companyContentMapper.batchUpdateSelective(contentList);
        companyPoolFormSupport.batchUpsertFormAnswer(shId, updateCompany);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchInsert(Integer shId, List<CompanyFormDto> addCompany) {
        if (addCompany.isEmpty()) {
            return;
        }
        String finalPwd = companyPoolFormSupport.getEncryptedDefaultCompanyPwd(shId);
        Date now = new Date();
        List<XhyCompany> companyList = addCompany.stream().map(e -> {
            XhyCompany company = new XhyCompany();
            BeanUtils.copyProperties(e, company);
            company.setId(e.getCompanyId());
            company.setPassword(finalPwd);
            applyGeo(company, true);
            company.setCreateTime(now);
            company.setUpdateTime(now);
            return company;
        }).collect(Collectors.toList());
        List<ZpCompanyContent> contentList = addCompany.stream().map(e -> {
            ZpCompanyContent content = new ZpCompanyContent();
            BeanUtils.copyProperties(e, content);
            content.setId(e.getCompanyId());
            return content;
        }).collect(Collectors.toList());
        companyMapper.batchInsertSelectiveWithoutGeneratedKeys(companyList);
        companyContentMapper.batchInsertSelectiveWithoutGeneratedKeys(contentList);
        companyPoolFormSupport.batchUpsertFormAnswer(shId, addCompany);
    }

    @Override
    public void genPassword(List<XhyCompany> xhyCompanies) {
        xhyCompanies.forEach(e -> {
            String plain = RandomUtil.randomString(RandomUtil.BASE_CHAR.toUpperCase(), 2)
                    + RandomUtil.randomString(RandomUtil.BASE_CHAR, 2)
                    + RandomUtil.randomNumbers(4);
            e.setPassword(AESUtil.aesEncrypt(plain));
        });
        if (!xhyCompanies.isEmpty()) {
            companyMapper.batchUpdateSelective(xhyCompanies);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInitPwd(Integer shId, String pwd) {
        companyPoolFormSupport.updateInitPwd(shId, pwd);
    }

    @Override
    public void resetPwd(Long companyId, String pwd) {
        XhyCompany company = companyMapper.selectByPrimaryKey(companyId);
        if (company == null || !Objects.equals(company.getShId(), AuthContext.current().requireShId())) {
            throw new NoAuthorityException();
        }
        company = new XhyCompany();
        company.setId(companyId);
        company.setPassword(AESUtil.aesEncrypt(pwd));
        company.setUpdateTime(new Date());
        companyMapper.updateByPrimaryKeySelective(company);
    }

    @Override
    public void updateCompanyIndustry(Integer shId, List<CompanyFormDto> companyListWithIndustry, Date now) {
        if (companyListWithIndustry == null || companyListWithIndustry.isEmpty()) {
            return;
        }
        List<ZpMemberIndustry> insertCompanyIndustryList = new ArrayList<>();
        for (CompanyFormDto eachCompany : companyListWithIndustry) {
            if (eachCompany.getIndustryIds() == null) {
                continue;
            }
            insertCompanyIndustryList.addAll(eachCompany.getIndustryIds().stream()
                    .filter(Objects::nonNull)
                    .map(e -> {
                        ZpMemberIndustry memberIndustry = new ZpMemberIndustry();
                        memberIndustry.setId(SequenceUtils.getLongSequence());
                        memberIndustry.setShId(shId);
                        memberIndustry.setCompanyId(eachCompany.getCompanyId());
                        memberIndustry.setIndustryId(e);
                        memberIndustry.setCreateTime(now);
                        memberIndustry.setUpdateTime(now);
                        memberIndustry.setDeleted(0);
                        return memberIndustry;
                    })
                    .collect(Collectors.toList()));
        }
        List<Long> needRemoveIndustryCompanyIds = insertCompanyIndustryList.stream()
                .map(ZpMemberIndustry::getCompanyId).distinct().collect(Collectors.toList());
        userIndustryService.deleteCompanyIndustry(shId, needRemoveIndustryCompanyIds);
        if (!insertCompanyIndustryList.isEmpty()) {
            userIndustryService.batchInsert(insertCompanyIndustryList);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertCompanyInfo(CompanyFormDto companyFormDto, String op) {
        if (StringUtils.isBlank(companyFormDto.getCompanyName())) {
            throw new ValidateException("单位名称不能为空");
        }
        Integer shId = companyFormDto.getShId();
        Date now = new Date();
        XhyCompany exist = companyQueryService.getExistByCompanyName(shId, companyFormDto.getCompanyName());
        if (StringUtils.isNotBlank(companyFormDto.getPassword())) {
            String storedCipher = null;
            if (companyFormDto.getCompanyId() != null) {
                XhyCompany loaded = companyMapper.selectByPrimaryKey(companyFormDto.getCompanyId());
                if (loaded != null) {
                    storedCipher = loaded.getPassword();
                }
            } else if (exist != null) {
                storedCipher = exist.getPassword();
            }
            if (storedCipher == null || !storedCipher.equals(companyFormDto.getPassword())) {
                companyFormDto.setPassword(AESUtil.aesEncrypt(companyFormDto.getPassword()));
            }
        }
        if (companyFormDto.getCompanyId() != null) {
            if (exist != null && !Objects.equals(exist.getId(), companyFormDto.getCompanyId())) {
                throw new ValidateException("该单位已存在");
            }
            XhyCompany company = new XhyCompany();
            BeanUtils.copyProperties(companyFormDto, company);
            company.setId(companyFormDto.getCompanyId());
            company.setShId(shId);
            company.setUpdateTime(now);
            update(company);
        } else {
            XhyCompany company = new XhyCompany();
            BeanUtils.copyProperties(companyFormDto, company);
            if (exist == null) {
                company.setId(SequenceUtils.getLongSequence());
                company.setCreateTime(now);
                company.setShId(shId);
                company.setUpdateTime(now);
                company.setDeleted(false);
                insert(company);
            } else {
                company.setId(exist.getId());
                company.setUpdateTime(now);
                update(company);
            }
            companyFormDto.setCompanyId(company.getId());
        }
        companyPoolFormSupport.saveCompanyFormAnswer(shId, companyFormDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(List<FormFieldBo> answers, Integer shId, Long userId) {
        XhyCompany adminExist = companyQueryService.getAdminExist(shId, userId);
        if (adminExist != null) {
            throw new ValidateException("目前单人仅支持注册一个单位，您已是：{}的管理员！", adminExist.getCompanyName());
        }
        XhyCompany memberCompany = companyMapper.getCompanyMemberByUserId(shId, userId);
        if (memberCompany != null) {
            throw new ValidateException("您已加入单位：{}，请勿重复注册！", memberCompany.getCompanyName());
        }
        CompanyFormDto companyFormDto = new CompanyFormDto();
        companyFormDto.setFormAnswers(answers);
        companyFormDto.fillPropertyValues();
        companyFormDto.setAdminId(userId);
        if (StringUtils.isBlank(companyFormDto.getCompanyName())) {
            throw new ValidateException("单位名称不能为空");
        }
        XhyCompany exist = companyQueryService.getExistByCompanyName(shId, companyFormDto.getCompanyName());
        if (exist != null) {
            throw new ValidateException("该单位已存在，如有疑问请联系秘书处！");
        }
        companyFormDto.setShId(shId);
        upsertCompanyInfo(companyFormDto, OpEnum.COMPANY_ADMIN.getCode());
    }

    @Override
    public void changeCompanyAdmin(Integer shId, Long companyId, Long userId) {
        XhyCompany company = new XhyCompany();
        company.setId(companyId);
        company.setAdminId(userId);
        company.setUpdateTime(new Date());
        companyMapper.updateByPrimaryKeySelective(company);
    }

    @Override
    public Map<String, Object> importPreview(Integer shId, MultipartFile file) throws IOException {
        return companyPoolFormSupport.importPreview(shId, file);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importCompany(String impKey, Integer shId) {
        return companyPoolFormSupport.importCompany(impKey, shId, this);
    }

    private void applyGeo(XhyCompany company, boolean ignoreEmpty) {
        if (StringUtils.isNotBlank(company.getWorkPlace())) {
            String[] geo = TencentGeoUtil.getGeoCodeByAddress(company.getWorkPlace());
            company.setLng(geo[0]);
            company.setLat(geo[1]);
            company.setRegionCode(geo[2]);
        } else if (!ignoreEmpty) {
            company.setLng("");
            company.setLat("");
            company.setRegionCode("");
        }
    }
}
