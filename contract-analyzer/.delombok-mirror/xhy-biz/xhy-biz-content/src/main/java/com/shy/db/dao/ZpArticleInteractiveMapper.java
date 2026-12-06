package com.shy.db.dao;

import com.shy.common.bo.ArticleInteractiveData;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpArticleInteractive;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpArticleInteractiveMapper extends CustomerMapper<ZpArticleInteractive> {

    int updateForwardsIncrease(Long id);

    int updatePostersIncrease(Long id);

    ArticleInteractiveData getArticleInteractiveData(@Param("shId") Integer shId, @Param("articleId") Long articleId, @Param("type") Integer type);

    void addView(@Param("id") Long id);

    List<ArticleInteractiveData> getArticleInteractiveDataByTypeAndIds(@Param("shId") Integer shId, @Param("ids") List<Long> ids, @Param("type") int type);

    List<ArticleInteractiveData> getArticleInteractiveDifDataByTypeAndIds(@Param("shId") Integer shId, @Param("ids") List<Long> ids, @Param("type") int type);

    /**
     * 活动意向浏览列表：有浏览且无报名请求（与看板 abandonCount 口径一致）
     */
    List<ZpArticleInteractive> getViewListExcludeSignedUp(@Param("shId") Integer shId,
                                                          @Param("articleId") Long articleId,
                                                          @Param("type") Integer type);
}