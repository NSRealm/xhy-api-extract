package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySignUpExpert;
import com.shy.db.vo.SignUpExpertVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhySignUpExpertMapper extends CustomerMapper<XhySignUpExpert> {

    List<SignUpExpertVo> getSignUpExperts(@Param("shId") Integer shId, @Param("suId") Long suId, @Param("keyword") String keyword);

    int updateTaskInfo(@Param("row") XhySignUpExpert row);

    XhySignUpExpert selectByIdForUpdate(@Param("id") Long id);

    int updateContractInfo(@Param("row") XhySignUpExpert row);

    int updateInvoiceAgencyId(@Param("row") XhySignUpExpert row);
}
