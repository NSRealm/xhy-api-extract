package com.shy.db.service;

import com.shy.db.entity.XhyCompanyBusiness;

import java.util.List;

/**
 * 单位工商信息查询（order 域，数据在 ZpCompanyBusinessMapper）。
 */
public interface CompanyBusinessQueryService {

    List<XhyCompanyBusiness> getCompanyBusiness(String companyName);

    void checkInvoiceHeader(Integer shId, String companyName, String taxNo);
}
