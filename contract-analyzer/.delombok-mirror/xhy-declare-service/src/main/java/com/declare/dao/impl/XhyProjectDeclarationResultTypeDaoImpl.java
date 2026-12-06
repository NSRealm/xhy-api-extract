package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclarationResultTypeDao;
import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclarationResultType;
import com.declare.mapper.XhyProjectDeclarationResultTypeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 项目申报-评选结果类型表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@Service
public class XhyProjectDeclarationResultTypeDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclarationResultTypeMapper, XhyProjectDeclarationResultType, XhyProjectDeclarationResultTypeBo> implements XhyProjectDeclarationResultTypeDao {

    @Override
    public List<XhyProjectDeclarationResultTypeBo> getByDeclarationId(Integer shId, Long declarationId, Long nodeId) {
        LambdaQueryWrapper<XhyProjectDeclarationResultType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclarationResultType::getShId, shId)
               .eq(XhyProjectDeclarationResultType::getDeclarationId, declarationId)
                .eq(nodeId != null, XhyProjectDeclarationResultType::getNodeId, nodeId)
                .isNull(nodeId == null, XhyProjectDeclarationResultType::getNodeId)
               .orderByAsc(XhyProjectDeclarationResultType::getCreateTime);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyProjectDeclarationResultTypeBo> getWithAllNode(Integer shId, Long declarationId) {
        LambdaQueryWrapper<XhyProjectDeclarationResultType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclarationResultType::getShId, shId)
                .eq(XhyProjectDeclarationResultType::getDeclarationId, declarationId)
                .orderByAsc(XhyProjectDeclarationResultType::getCreateTime);
        return this.selectList(wrapper);
    }

}
