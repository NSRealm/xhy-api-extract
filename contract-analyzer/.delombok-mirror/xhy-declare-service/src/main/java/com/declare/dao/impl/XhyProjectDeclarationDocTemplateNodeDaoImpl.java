package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.declare.dao.XhyProjectDeclarationDocTemplateNodeDao;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateNodeBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclarationDocTemplateNode;
import com.declare.entity.po.XhyProjectDeclarationDocTemplateType;
import com.declare.mapper.XhyProjectDeclarationDocTemplateNodeMapper;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 项目申报模板和流程节点关联表
 *
 * @author
 * @since 2025-11-05
 */
@Service
public class XhyProjectDeclarationDocTemplateNodeDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclarationDocTemplateNodeMapper, XhyProjectDeclarationDocTemplateNode, XhyProjectDeclarationDocTemplateNodeBo>
        implements XhyProjectDeclarationDocTemplateNodeDao {

    @Override
    public XhyProjectDeclarationDocTemplateNodeBo getByNodeId(Long nodeId) {
        LambdaQueryWrapper<XhyProjectDeclarationDocTemplateNode> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhyProjectDeclarationDocTemplateNode::getNodeId, nodeId);
        return selectLimitOne(queryWrapper);
    }

    @Override
    public List<XhyProjectDeclarationDocTemplateNodeBo> getByNodeIds(List<Long> nodeIds) {
        LambdaQueryWrapper<XhyProjectDeclarationDocTemplateNode> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(XhyProjectDeclarationDocTemplateNode::getNodeId, nodeIds);
        return selectList(queryWrapper);
    }

    @Override
    public List<XhyProjectDeclarationDocTemplateNodeBo> getByTemplateIds(List<Long> templateIds) {
        if (templateIds == null || templateIds.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyProjectDeclarationDocTemplateNode> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(XhyProjectDeclarationDocTemplateNode::getTemplateId, templateIds);
        return selectList(queryWrapper);
    }

    @Override
    public boolean removeByTemplateId(Long templateId) {
        LambdaUpdateWrapper<XhyProjectDeclarationDocTemplateNode> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(XhyProjectDeclarationDocTemplateNode::getTemplateId, templateId);
        wrapper.set(XhyProjectDeclarationDocTemplateNode::getDeleted, true);
        return update(wrapper);
    }

    @Override
    public boolean removeByNodeId(Long NodeId) {
        LambdaUpdateWrapper<XhyProjectDeclarationDocTemplateNode> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(XhyProjectDeclarationDocTemplateNode::getNodeId, NodeId);
        wrapper.set(XhyProjectDeclarationDocTemplateNode::getDeleted, true);
        return update(wrapper);
    }

}

