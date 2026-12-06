package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySecretariatDeptMember;
import com.shy.db.vo.SecretariatDeptMemberVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 秘书处部门成员 Mapper（禅道 #4063）。除列表查询外全部走 ZPExample，无自定义 SQL。
 */
@Mapper
public interface XhySecretariatDeptMemberMapper extends CustomerMapper<XhySecretariatDeptMember> {

    /**
     * 部门成员列表（带上姓名/手机号，实时取 xhy_user），供 console 成员管理页分页展示。
     *
     * @param shId   协会id
     * @param deptId 部门id
     */
    List<SecretariatDeptMemberVo> selectMemberList(@Param("shId") Integer shId, @Param("deptId") Long deptId);
}
