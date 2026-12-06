package com.declare.dao.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.declare.dao.XhyProjectDeclarationDocTemplateTypeDao;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateTypeBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclarationDocTemplateType;
import com.declare.mapper.XhyProjectDeclarationDocTemplateTypeMapper;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 项目申报模板和申报类型关联表
 *
 * @author
 * @since 2025-11-05
 */
@Service
public class XhyProjectDeclarationDocTemplateTypeDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclarationDocTemplateTypeMapper, XhyProjectDeclarationDocTemplateType, XhyProjectDeclarationDocTemplateTypeBo>
        implements XhyProjectDeclarationDocTemplateTypeDao {

    @Override
    public List<XhyProjectDeclarationDocTemplateTypeBo> getByTemplateId(Long templateId){
        LambdaQueryWrapper<XhyProjectDeclarationDocTemplateType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclarationDocTemplateType::getTemplateId, templateId);
        return this.selectList(wrapper);
    }

    @Override
    public Map<Long, List<XhyProjectDeclarationDocTemplateTypeBo>> getByTemplateIds(List<Long> templateIds){
        if(CollUtil.isEmpty(templateIds)){
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<XhyProjectDeclarationDocTemplateType> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyProjectDeclarationDocTemplateType::getTemplateId, templateIds);
        return this.selectList(wrapper).stream().collect(Collectors.groupingBy(XhyProjectDeclarationDocTemplateTypeBo::getTemplateId));
    }

    @Override
    public boolean removeByTemplateId(Long templateId) {
        LambdaUpdateWrapper<XhyProjectDeclarationDocTemplateType> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(XhyProjectDeclarationDocTemplateType::getTemplateId, templateId);
        wrapper.set(XhyProjectDeclarationDocTemplateType::getDeleted, true);
        return update(wrapper);
    }

}


