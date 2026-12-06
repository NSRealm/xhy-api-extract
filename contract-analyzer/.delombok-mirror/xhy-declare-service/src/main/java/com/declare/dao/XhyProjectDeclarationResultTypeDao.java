package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclarationResultType;

import java.util.List;

/**
 * <p>
 * 项目申报-评选结果类型表 服务类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public interface XhyProjectDeclarationResultTypeDao extends XhyBaseDao<XhyProjectDeclarationResultType, XhyProjectDeclarationResultTypeBo> {

    /**
     * 根据申报ID获取评选结果类型列表
     *
     * @param shId 协会ID
     * @param declarationId 申报ID
     * @param nodeId 关联的节点id
     * @return 评选结果类型列表
     */
    List<XhyProjectDeclarationResultTypeBo> getByDeclarationId(Integer shId, Long declarationId, Long nodeId);


    /**
     * 获取评选结果类型列表 包含所有关联了节点的类型
     */
    List<XhyProjectDeclarationResultTypeBo> getWithAllNode(Integer shId, Long declarationId);
}
