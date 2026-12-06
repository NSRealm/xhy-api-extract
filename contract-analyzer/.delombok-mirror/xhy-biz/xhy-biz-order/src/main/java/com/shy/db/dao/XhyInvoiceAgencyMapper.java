package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyInvoiceAgency;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface XhyInvoiceAgencyMapper extends CustomerMapper<XhyInvoiceAgency> {

    XhyInvoiceAgency selectBySignUpExpertId(@Param("signUpExpertId") Long signUpExpertId);

    List<String> getExistFeeName(@Param("shId") Integer shId, @Param("keyword") String keyword);

    List<XhyInvoiceAgency> getFeeListByShId(@Param("shId") Integer shId, @Param("keyword") String keyword, @Param("loggedInUserIds") List<Long> loggedInUserIds);

    BigDecimal getTotalAmount(@Param("shId") Integer shId, @Param("keyword") String keyword,
                              @Param("loggedInUserIds") List<Long> loggedInUserIds);
}
