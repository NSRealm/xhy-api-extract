package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.shy.common.entity.CompanyBusinessInfo;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CompanyInfoQuery;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpCompanyBusinessMapper;
import com.shy.db.eleInvoice.util.InvoiceTextUtils;
import com.shy.db.entity.XhyCompanyBusiness;
import com.shy.db.service.CompanyBusinessQueryService;
import com.shy.db.spi.order.PayChamberConfigProvider;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CompanyBusinessQueryServiceImpl implements CompanyBusinessQueryService {

    @Autowired
    private ZpCompanyBusinessMapper companyBusinessMapper;

    @Autowired
    private PayChamberConfigProvider payChamberConfigProvider;

    @Override
    public void checkInvoiceHeader(Integer shId, String companyName, String taxNo) {
        // 发票抬头校验开关由 chamber 域经 SPI 提供（配置缺失时在实现内报参数错误，保持原语义）
        if (!payChamberConfigProvider.isInvoiceHeaderCheckEnabled(shId)) {
            return;
        }
        // 抬头 / 税号里可能粘进来换行符（页面上不可见），比较前先按开票提交的同一口径清洗，
        // 否则会先在这里报"抬头税号不一致"，用户永远看不到后面的开票
        String buyerName = InvoiceTextUtils.stripLineBreak(companyName);
        String buyerTaxNo = InvoiceTextUtils.stripLineBreak(taxNo);
        ZPExample example = new ZPExample(XhyCompanyBusiness.class);
        example.or().andLike("creditCode", buyerTaxNo);
        XhyCompanyBusiness companyBusiness = companyBusinessMapper.selectByExampleLimitOne(example);
        if (companyBusiness != null) {
            AssertUtils.error(!Objects.equals(buyerName, companyBusiness.getCompanyName()), "发票抬头税号不一致！请核对，抬头：{}，税号：{}", companyBusiness.getCompanyName(), companyBusiness.getCreditCode());
        } else {
            List<CompanyBusinessInfo> businessInfos = CompanyInfoQuery.searchByCompanyName(buyerTaxNo);
            AssertUtils.error(CollUtil.isEmpty(businessInfos), "税号不合法！");
            CompanyBusinessInfo companyBusinessInfo = businessInfos.get(0);
            AssertUtils.error(!Objects.equals(buyerName, companyBusinessInfo.getCompanyName()), "发票抬头税号不一致！请核对，抬头：{}，税号：{}", companyBusinessInfo.getCompanyName(), companyBusinessInfo.getCreditCode());
        }
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<XhyCompanyBusiness> getCompanyBusiness(String companyName) {
        PageHelper.startPage(1, 20);
        List<XhyCompanyBusiness> companyBusiness = selectCompanyBusinessByName(companyName);
        if (!companyBusiness.isEmpty()) {
            return companyBusiness;
        }
        List<CompanyBusinessInfo> companyBusinessInfo = CompanyInfoQuery.searchByCompanyName(companyName);
        if (companyBusinessInfo == null || companyBusinessInfo.isEmpty()) {
            return null;
        }
        Date now = new Date();
        List<XhyCompanyBusiness> businessList = companyBusinessInfo.stream()
                .map(e -> {
                    XhyCompanyBusiness business = new XhyCompanyBusiness();
                    business.setId(SequenceUtils.getLongSequence());
                    business.setCompanyName(e.getCompanyName());
                    business.setCreditCode(e.getCreditCode());
                    business.setRegisterNo(e.getRegNumber());
                    business.setBusinessStatus(e.getRegStatus1());
                    business.setOrganizationCode(e.getOrgNumber());
                    business.setLegalRepresentative(e.getLegalPersonName());
                    business.setRegisterFund(e.getRegCapital());
                    business.setIncorporationDate(e.getEstablishTime());
                    business.setCreateTime(now);
                    return business;
                }).collect(Collectors.toList());
        List<XhyCompanyBusiness> result = new ArrayList<>(businessList);
        List<String> creditCodes = businessList.stream()
                .map(XhyCompanyBusiness::getCreditCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Set<String> existCreditCodes = selectCompanyBusinessByCreditCodes(creditCodes).stream()
                .map(XhyCompanyBusiness::getCreditCode)
                .collect(Collectors.toSet());
        Set<String> pendingCreditCodes = new HashSet<>();
        businessList.removeIf(e -> {
            if (StringUtils.isBlank(e.getCreditCode())) {
                return true;
            }
            if (existCreditCodes.contains(e.getCreditCode())) {
                return true;
            }
            return !pendingCreditCodes.add(e.getCreditCode());
        });
        if (!businessList.isEmpty()) {
            companyBusinessMapper.batchInsertSelectiveWithoutGeneratedKeys(businessList);
        }
        return result;
    }

    private List<XhyCompanyBusiness> selectCompanyBusinessByName(String companyName) {
        ZPExample example = new ZPExample(XhyCompanyBusiness.class);
        example.or().andLike("companyName", "%" + companyName + "%");
        return companyBusinessMapper.selectByExample(example);
    }

    private List<XhyCompanyBusiness> selectCompanyBusinessByCreditCodes(List<String> creditCodes) {
        if (CollUtil.isEmpty(creditCodes)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyCompanyBusiness.class);
        example.or().andIn("creditCode", creditCodes);
        return companyBusinessMapper.selectByExample(example);
    }
}
