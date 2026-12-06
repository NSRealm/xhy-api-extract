package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberIndustry;
import com.shy.db.vo.CompanyInfoVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpMemberIndustryMapper extends CustomerMapper<ZpMemberIndustry> {

    List<CompanyInfoVo> companyInfoList(@Param("shId") Integer shId, @Param("companyName") String companyName, @Param("tagName") String tagName);


    ZpMemberIndustry getMemberIndustryByIndustryId(@Param("shId") Integer shId, @Param("industryId") Integer industryId);

    List<ZpMemberIndustry> getMemberDataByShId(@Param("shId") Integer shId);
}
