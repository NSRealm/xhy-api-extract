package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectExpertScoreCategoryDao;
import com.declare.entity.bo.XhyProjectExpertScoreCategoryBo;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.declare.entity.po.XhyProjectExpertScoreCategory;
import com.declare.mapper.XhyProjectExpertScoreCategoryMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 专家评审打分类别表 Dao 实现
 */
@Service
public class XhyProjectExpertScoreCategoryDaoImpl extends XhyBaseDaoImpl<XhyProjectExpertScoreCategoryMapper, XhyProjectExpertScoreCategory, XhyProjectExpertScoreCategoryBo>
        implements XhyProjectExpertScoreCategoryDao {

    @Override
    public List<XhyProjectExpertScoreCategoryBo> getByDeclarationId(Long declarationId) {
        LambdaQueryWrapper<XhyProjectExpertScoreCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectExpertScoreCategory::getDeclarationId, declarationId)
                .orderByAsc(XhyProjectExpertScoreCategory::getSortOrder)
                .orderByDesc(XhyProjectExpertScoreCategory::getCreateTime);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyProjectExpertScoreCategoryBo> findByIds(Integer shId, Long declarationId, List<Long> ids) {
        LambdaQueryWrapper<XhyProjectExpertScoreCategory> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.in(XhyProjectExpertScoreCategory::getId, ids)
                .eq(XhyProjectExpertScoreCategory::getDeclarationId, declarationId)
                .eq(XhyProjectExpertScoreCategory::getShId, shId)
                .orderByAsc(XhyProjectExpertScoreCategory::getSortOrder)
                .orderByDesc(XhyProjectExpertScoreCategory::getCreateTime);
        return selectList(queryWrapper);
    }

    @Override
    public Integer getMaxSort(Integer shId, Long declarationId) {
        return this.baseMapper.getMaxSort(shId, declarationId);
    }
}

