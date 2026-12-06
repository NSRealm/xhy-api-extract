package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCompanyParty;
import com.shy.db.vo.CompanyPartyVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyCompanyPartyMapper extends CustomerMapper<XhyCompanyParty> {

    List<CompanyPartyVo> getList(@Param("shId") Integer shId, @Param("companyName") String companyName);

}