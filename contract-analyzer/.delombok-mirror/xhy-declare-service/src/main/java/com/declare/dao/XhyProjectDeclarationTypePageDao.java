package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclarationTypePageBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclarationTypePage;

import java.util.List;

/**
 * 申报类型单独表单页关联表
 *
 * @author
 * @since 2025-11-05
 */
public interface XhyProjectDeclarationTypePageDao extends XhyBaseDao<XhyProjectDeclarationTypePage, XhyProjectDeclarationTypePageBo> {

    /**
     * 获取申报的类型和表单页关联对象
     * @param declareId 申报id
     * @param typeId 申报类型id
     * @param originPageId 开启类型分页的表单页id
     * @return
     */
    List<XhyProjectDeclarationTypePageBo> getTypePageBos(Long declareId, Long typeId, Long originPageId);

    /**
     * 根据申报类型删除表单页关联关系
     * @param typeId
     */
    void deleteByTypeId(Long typeId);

    /**
     * 根据表单页id删除表单页关联关系
     */
    void deleteByOriginPageId(Long originPageId);

}


