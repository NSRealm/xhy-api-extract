package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.db.entity.ZpArticleInteractive;

import java.util.List;
import java.util.Map;

public interface ArticleInteractiveService {

    Map<String, Object> getStatisticsByArticleId(Integer shId, Long articleId, String openId, Integer type,Long userId);

    void addInteractive(ZpArticleInteractive record);

    ZpArticleInteractive getInteractiveByUserId(Integer shId, Long articleId, Long userId, Integer type);

    /**
     * 按课程维度查观看记录（模型 2）：课时观看记录用报名课程 id，在线课堂课时用 0。
     */
    ZpArticleInteractive getInteractiveByUserId(Integer shId, Long articleId, Long userId, Integer type, Long courseId);

    List<ZpArticleInteractive> getInteractiveByArticleIds(Integer shId, List<Long> articleIds, Long userId, Integer type);

    /**
     * 换人等场景按课程维度查观看记录，避免把同一课时在别的课程下的进度一起迁移。
     */
    List<ZpArticleInteractive> getInteractiveByArticleIds(Integer shId, List<Long> articleIds, Long userId,
                                                          Integer type, Long courseId);

    void updateById(ZpArticleInteractive interactive, XhyPrincipal principal);

    void addOrUpdateInteractive(Integer shId, Long articleId, Long userId, Integer type);

    ArticleInteractiveData getArticleInteractiveData(Integer shId, Long articleId, int type);

    Map<Long, ArticleInteractiveData> getDataByTypeAndArticleIds(Integer shId, int type, List<Long> ids);

    /**
     * 修改实际展示交互数据，即userId=-1的那条数据
     *
     * @param type    类型
     * @param likeNum
     * @return
     */
    void updateInteractiveDisplay(Long subjectId, Integer shId, Integer viewDisplay, int type, Integer likeNum);

    Map<Long, ZpArticleInteractive> getByArticleIdsAndUserId(List<Long> subjectIds, Long userId, Integer shId, int type);

    /**
     * 按课程维度取课时观看进度（模型 2）：同一课时在引用课程里各有一条记录。
     */
    Map<Long, ZpArticleInteractive> getByArticleIdsAndUserId(List<Long> subjectIds, Long userId, Integer shId,
                                                             int type, Long courseId);

    List<ZpArticleInteractive> getViewList(Long articleId, Integer shId, int type);

    /**
     * 分页浏览列表
     * @param excludeSignedUp 为 true 且 type=活动(3) 时，排除已有报名请求的用户（看板「意向」口径）
     */
    Map<String, Object> getViewListWithPage(Integer shId, Long subjectId, Integer type, Integer page, Integer size,
                                            Boolean excludeSignedUp);

    void batchUpdate(List<ZpArticleInteractive> articleInteractiveList);
}
