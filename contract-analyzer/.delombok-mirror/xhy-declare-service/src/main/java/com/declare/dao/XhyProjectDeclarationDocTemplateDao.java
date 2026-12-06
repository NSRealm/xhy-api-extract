package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclarationDocTemplateBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclarationDocTemplate;

import java.util.List;

/**
 * <p>
 * 项目申报导出模板关联表 服务类
 * </p>
 *
 * @author
 * @since 2024-12-19
 */
public interface XhyProjectDeclarationDocTemplateDao extends XhyBaseDao<XhyProjectDeclarationDocTemplate, XhyProjectDeclarationDocTemplateBo> {

    /**
     * 根据项目申报id获取模板列表
     *
     * @param declarationId 项目申报id
     * @param type 模板类型
     * @return 模板列表
     */
    List<XhyProjectDeclarationDocTemplateBo> getByDeclarationIdAndType(Long declarationId, Integer type);

}
