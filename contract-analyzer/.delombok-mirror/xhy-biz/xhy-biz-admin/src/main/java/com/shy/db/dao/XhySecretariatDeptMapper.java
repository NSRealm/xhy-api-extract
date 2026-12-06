package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySecretariatDept;
import com.shy.db.vo.SecretariatDeptVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 秘书处部门 Mapper（禅道 #4063）。除列表查询外全部走 ZPExample，无自定义 SQL。
 */
@Mapper
public interface XhySecretariatDeptMapper extends CustomerMapper<XhySecretariatDept> {

    /**
     * 部门列表（带成员数），供 console 部门管理页分页展示。
     *
     * @param shId    协会id
     * @param keyword 部门名称模糊关键字，可为空
     */
    List<SecretariatDeptVo> selectDeptList(@Param("shId") Integer shId, @Param("keyword") String keyword);
}
