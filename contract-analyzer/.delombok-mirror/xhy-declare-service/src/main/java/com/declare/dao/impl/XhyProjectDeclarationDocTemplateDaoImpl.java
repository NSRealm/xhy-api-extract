package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclarationDocTemplateDao;
import com.declare.entity.bo.XhyProjectDeclarationDocTemplateBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectDeclarationDocTemplate;
import com.declare.mapper.XhyProjectDeclarationDocTemplateMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 项目申报导出模板关联表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-12-19
 */
@Service
public class XhyProjectDeclarationDocTemplateDaoImpl extends XhyBaseDaoImpl<XhyProjectDeclarationDocTemplateMapper, XhyProjectDeclarationDocTemplate, XhyProjectDeclarationDocTemplateBo> implements XhyProjectDeclarationDocTemplateDao {

    @Override
    public List<XhyProjectDeclarationDocTemplateBo> getByDeclarationIdAndType(Long declarationId, Integer type) {
        LambdaQueryWrapper<XhyProjectDeclarationDocTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclarationDocTemplate::getDeclarationId, declarationId);
        if(type != null){
            wrapper.eq(XhyProjectDeclarationDocTemplate::getType, type);
        }
        wrapper.orderByDesc(XhyProjectDeclarationDocTemplate::getCreateTime);
        return this.selectList(wrapper);
    }

}
