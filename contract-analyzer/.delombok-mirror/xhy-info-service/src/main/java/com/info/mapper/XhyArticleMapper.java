package com.info.mapper;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyArticle;
import com.info.entity.vo.CategoryArticleVo;
import com.shy.common.dto.ArticleSearchDto;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 
 * @since 2025-04-23
 */
public interface XhyArticleMapper extends BaseMapper<XhyArticle> {

    List<XhyArticleBo> getListByCategoryIds(@Param("shId") Integer shId, @Param("categoryIds") List<Integer> categoryIds);

    XhyPage<XhyArticleBo> getNoCategoryArticle(@Param("page") XhyPage<XhyArticleBo> page, @Param("shId") Integer shId, @Param("articleIds") List<Integer> articleIds, @Param("branchId") Integer branchId, @Param("keyword") String keyword);

    XhyPage<XhyArticleBo> getByTitleForAdmin(@Param("page") XhyPage<XhyArticleBo> page, @Param("articleSearchDto") ArticleSearchDto articleSearchDto);

    Long getOnlineCountByCategorySn(@Param("shId") Integer shId, @Param("categorySn") Integer categorySn, @Param("branchId") Integer branchId);

    void clearQuestionnaire(@Param("id") Integer id);

    void cleanRemoteUrl(@Param("id") Integer id);

    List<XhyArticleBo> getArticleByCategoryId(@Param("shId") Integer shId, @Param("categoryId") Integer categoryId, @Param("limit") int limit);

    void updatePublishTerm(@Param("shId") Integer shId, @Param("visible") Integer visible, @Param("id") Integer id);

    int updateArticleOuterLink(@Param("shId") Integer shId, @Param("id") Integer id, @Param("resourceType") Integer resourceType, @Param("remoteUrl") String remoteUrl);

    int updateArticleOuterLinkToNull(@Param("shId") Integer shId, @Param("id") Integer id);

    List<XhyArticleBo> searchTitle(@Param("shId") Integer shId, @Param("keyword") String keyword, @Param("requestType") Integer requestType, @Param("parentSn") Integer parentSn);

    XhyPage<XhyArticleBo> getByTitle(@Param("page") XhyPage<XhyArticleBo> page, @Param("shId") Integer shId,
                                     @Param("title") String title,
                                     @Param("publishStatus") Integer publishStatus, @Param("leaveList") List<Integer> leaveList,
                                     @Param("branchId") Integer branchId, @Param("showEmptyTitle") boolean showEmptyTitle,
                                     @Param("visibleList") List<Integer> visibleList, @Param("isAdmin") boolean isAdmin,
                                     @Param("tagId") Integer tagId);

    XhyPage<XhyArticleBo> getOtherChamberRecentNews(@Param("page") XhyPage<XhyArticleBo> page, @Param("shId") Integer shId, @Param("title") String title, @Param("otherShId") Integer otherShId, @Param("startTime") DateTime startTime);

    int clearArticlesImg(@Param("shId") Integer shId, @Param("articleIdList") List<Integer> articleIdList);

    XhyPage<XhyArticleBo> getArticleListByUserId(@Param("page") XhyPage<XhyArticleBo> page, @Param("shId") Integer shId, @Param("userId") Long userId);

    List<CategoryArticleVo> categoryArticle(@Param("shId") Integer shId, @Param("categorySn") Integer categorySn);

    List<XhyArticleBo> findByPublishTime(@Param("shId") Integer shId, @Param("startTime") Date startTime, @Param("endTime") Date endTime,
                                         @Param("offset") Integer offset, @Param("limit") Integer limit);

    List<String> getSourceList(@Param("source") String source, @Param("shId") Integer shId);

    List<Integer> getIdList(@Param("shId") Integer shId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    Integer countByPublishTime(@Param("shId") Integer shId, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    void deleteWithEs(@Param("articleId") Integer articleId, @Param("shId") Integer shId);
}
