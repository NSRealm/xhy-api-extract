package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclarationTypeBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclarationType;

import java.util.List;

/**
 * <p>
 * 项目申报-申报类型表 服务类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public interface XhyProjectDeclarationTypeDao extends XhyBaseDao<XhyProjectDeclarationType, XhyProjectDeclarationTypeBo> {

    /**
     * 根据申报ID获取申报类型列表
     *
     * @param shId 协会ID
     * @param declarationId 申报ID
     * @return 申报类型列表
     */
    List<XhyProjectDeclarationTypeBo> getByDeclarationId(Integer shId, Long declarationId);

    /**
     * 根据申报ID删除申报类型
     *
     * @param shId 协会ID
     * @param declarationId 申报ID
     * @return 删除数量
     */
    int deleteByDeclarationId(Integer shId, Long declarationId);

}
