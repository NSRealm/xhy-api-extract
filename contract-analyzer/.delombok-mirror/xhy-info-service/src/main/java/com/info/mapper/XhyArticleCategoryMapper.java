package com.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.info.bo.ArticleCategoryInfo;
import com.info.entity.po.XhyArticleCategory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 
 * @since 2025-04-23
 */
public interface XhyArticleCategoryMapper extends BaseMapper<XhyArticleCategory> {

    List<ArticleCategoryInfo> getCategoryInfoByArticleId(@Param("articleIds") List<Integer> articleIds);
}
