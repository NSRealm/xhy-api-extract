package com.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.info.entity.bo.XhyCategoryBo;
import com.info.entity.po.XhyCategory;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 
 * @since 2025-04-23
 */
public interface XhyCategoryMapper extends BaseMapper<XhyCategory> {

    void deleteByArticleId(@Param("shId") Integer shId, @Param("articleId") Integer articleId, @Param("parentSn") Integer parentSn);

    void updateOnLineByArticleId(@Param("shId") Integer shId, @Param("articleId") Integer articleId, @Param("parentSn") Integer parentSn, @Param("online") Integer online);

    List<XhyCategoryBo> getByArticleId(@Param("shId") Integer shId, @Param("articleId") Integer articleId);

    /**
     * 根据栏目 获取其 文章列表
     *
     * @param shId             商会id
     * @param publishTerm      发布端
     * @param parentSns        栏目categorySn
     * @param specialColumnSet 要排除的
     */
    List<Integer> getLeaveList(@Param("shId") Integer shId, @Param("publishTerm") List<Integer> publishTerm, @Param("parentSns") List<Integer> parentSns, @Param("excludeCategorySn") Set<Integer> specialColumnSet);

    void updateDeleteSort(@Param("shId") Integer shId, @Param("parentSn") Integer parentSn, @Param("sort") Integer sort, @Param("branchId") Integer branchId, @Param("type") Integer type);

    XhyCategoryBo getUpOrDown_self(@Param("shId") Integer shId, @Param("parentSn") Integer parentSn, @Param("orderSort") Integer orderSort, @Param("upDown") Integer upDown, @Param("branchId") Integer branchId, @Param("type") Integer type);

    Integer selectPublishTermByCategorySn(@Param("categorySn") Integer categorySn, @Param("shId") Integer shId);

    Integer selectMaxOrderSort(@Param("shId") Integer shId, @Param("parentSn") Integer parentSn, @Param("branchId") Integer branchId, @Param("type") Integer type);

    Integer selectMaxCategory(@Param("shId") Integer shId, @Param("parentSn") Integer parentSn, @Param("type") Integer type);

    Integer getDeletedCategory(@Param("shId") Integer shId, @Param("parentSn") Integer parentSn);
}
