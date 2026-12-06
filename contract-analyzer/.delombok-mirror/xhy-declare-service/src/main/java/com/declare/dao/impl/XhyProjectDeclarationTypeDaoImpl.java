package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclarationTypeDao;
import com.declare.entity.bo.XhyProjectDeclarationTypeBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclarationType;
import com.declare.mapper.XhyProjectDeclarationTypeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 项目申报-申报类型表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@Service
public class XhyProjectDeclarationTypeDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclarationTypeMapper, XhyProjectDeclarationType, XhyProjectDeclarationTypeBo> implements XhyProjectDeclarationTypeDao {

    @Override
    public List<XhyProjectDeclarationTypeBo> getByDeclarationId(Integer shId, Long declarationId) {
        LambdaQueryWrapper<XhyProjectDeclarationType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclarationType::getShId, shId)
               .eq(XhyProjectDeclarationType::getDeclarationId, declarationId)
               .orderByAsc(XhyProjectDeclarationType::getCreateTime);
        return this.selectList(wrapper);
    }

    @Override
    public int deleteByDeclarationId(Integer shId, Long declarationId) {
        LambdaQueryWrapper<XhyProjectDeclarationType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclarationType::getShId, shId)
               .eq(XhyProjectDeclarationType::getDeclarationId, declarationId);
        return baseMapper.delete(wrapper);
    }

}
