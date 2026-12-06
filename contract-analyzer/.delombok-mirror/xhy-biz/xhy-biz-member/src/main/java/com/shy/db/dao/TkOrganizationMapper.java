package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.OrganizationCountDto;
import com.shy.db.entity.TkOrganization;
import com.shy.db.vo.ZpOrganizationDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TkOrganizationMapper extends CustomerMapper<TkOrganization> {

    List<ZpOrganizationDetail> selectDetail(@Param("shId") Integer shId, @Param("orgId") Integer orgId);

    void updateDeleteSort(@Param("shId") Integer shId, @Param("orderSort") Integer orderSort);

    void updateAddSort(@Param("shId") Integer shId, @Param("orderSort") Integer orderSort,
                       @Param("branchId") Integer branchId);

    Integer selectMaxOrgCode(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("jobType") Integer jobType);

    List<OrganizationCountDto> countOrganization(@Param("shId") Integer shId);

}
