package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclarationDocTemplateNodeBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclarationDocTemplateNode;

import java.util.List;

/**
 * 项目申报模板和流程节点关联表
 *
 * @author
 * @since 2025-11-05
 */
public interface XhyProjectDeclarationDocTemplateNodeDao extends XhyBaseDao<XhyProjectDeclarationDocTemplateNode, XhyProjectDeclarationDocTemplateNodeBo> {

    /**
     * 根据节点id 获取对应的模板-流程节点关联关系
     */
    XhyProjectDeclarationDocTemplateNodeBo getByNodeId(Long nodeId);

    /**
     * 根据节点id 获取对应的模板-流程节点关联关系
     */
    List<XhyProjectDeclarationDocTemplateNodeBo> getByNodeIds(List<Long> nodeIds);

    /**
     * 根据模板id获取节点关联关系
     */
    List<XhyProjectDeclarationDocTemplateNodeBo> getByTemplateIds(List<Long> templateIds);

    /**
     * 根据模板删除所有关联关系
     * @param templateId
     */
    boolean removeByTemplateId(Long templateId);

    /**
     * 根据节点id删除所有关联关系
     * @param NodeId
     */
    boolean removeByNodeId(Long NodeId);

}

