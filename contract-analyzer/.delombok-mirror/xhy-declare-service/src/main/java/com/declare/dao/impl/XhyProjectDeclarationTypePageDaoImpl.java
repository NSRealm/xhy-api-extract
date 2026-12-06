package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.declare.entity.bo.XhyProjectDeclarationTypePageBo;
import com.declare.entity.po.XhyProjectDeclarationTypePage;
import com.declare.mapper.XhyProjectDeclarationTypePageMapper;
import com.declare.dao.XhyProjectDeclarationTypePageDao;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.List;

/**
 * 申报类型单独表单页关联表
 *
 * @author
 * @since 2025-11-05
 */
@Service
public class XhyProjectDeclarationTypePageDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclarationTypePageMapper, XhyProjectDeclarationTypePage, XhyProjectDeclarationTypePageBo>
        implements XhyProjectDeclarationTypePageDao {

    @Override
    public List<XhyProjectDeclarationTypePageBo> getTypePageBos(Long declareId, Long typeId, Long originPageId) {
        // 使用mapper方式查询
        return baseMapper.getTypePageBos(declareId, typeId, originPageId);
    }

    @Override
    public void deleteByTypeId(Long typeId){
        LambdaUpdateWrapper<XhyProjectDeclarationTypePage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(XhyProjectDeclarationTypePage::getTypeId, typeId);
        wrapper.set(XhyProjectDeclarationTypePage::getDeleted, true);
        update(wrapper);
    }

    @Override
    public void deleteByOriginPageId(Long originPageId){
        LambdaUpdateWrapper<XhyProjectDeclarationTypePage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(XhyProjectDeclarationTypePage::getOriginPageId, originPageId);
        wrapper.set(XhyProjectDeclarationTypePage::getDeleted, true);
        update(wrapper);
    }

}


