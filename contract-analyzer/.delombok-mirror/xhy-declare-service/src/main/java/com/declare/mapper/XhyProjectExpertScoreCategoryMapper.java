package com.declare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.declare.entity.po.XhyProjectExpertScoreCategory;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 专家评审打分类别表 Mapper 接口
 */
public interface XhyProjectExpertScoreCategoryMapper extends BaseMapper<XhyProjectExpertScoreCategory> {

    Integer getMaxSort(@Param("shId") Integer shId, @Param("declarationId") Long declarationId);
}

