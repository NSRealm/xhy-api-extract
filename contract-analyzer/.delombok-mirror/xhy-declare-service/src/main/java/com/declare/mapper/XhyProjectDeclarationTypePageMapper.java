package com.declare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.declare.entity.bo.XhyProjectDeclarationTypePageBo;
import com.declare.entity.po.XhyProjectDeclarationTypePage;

import java.util.List;

/**
 * 申报类型单独表单页关联表 Mapper 接口
 *
 * @author
 * @since 2025-11-05
 */
public interface XhyProjectDeclarationTypePageMapper extends BaseMapper<XhyProjectDeclarationTypePage> {

    /**
     * 获取申报的类型和表单页关联对象
     *
     * @param declareId    申报id
     * @param typeId       申报类型id
     * @param originPageId 开启类型分页的表单页id
     * @return 关联对象列表
     */
    List<XhyProjectDeclarationTypePageBo> getTypePageBos(Long declareId, Long typeId, Long originPageId);

}


