package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclarationDocTemplateTypeBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclarationDocTemplateType;

import java.util.List;
import java.util.Map;

/**
 * 项目申报模板和申报类型关联表
 *
 * @author
 * @since 2025-11-05
 */
public interface XhyProjectDeclarationDocTemplateTypeDao extends XhyBaseDao<XhyProjectDeclarationDocTemplateType, XhyProjectDeclarationDocTemplateTypeBo> {

    List<XhyProjectDeclarationDocTemplateTypeBo> getByTemplateId(Long templateId);

    /**
     * 根据模板id查询
     * @return
     */
    Map<Long, List<XhyProjectDeclarationDocTemplateTypeBo>> getByTemplateIds(List<Long> templateIds);

    /**
     * 根据模板删除所有关联关系
     * @param templateId
     */
    boolean removeByTemplateId(Long templateId);

}


