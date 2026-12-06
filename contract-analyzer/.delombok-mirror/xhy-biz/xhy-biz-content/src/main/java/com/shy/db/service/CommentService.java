package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.entity.ZpComment;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/22
 */
public interface CommentService {

    Map<String, Object> getList(Long subjectId, Integer type, Integer onShow, Integer page, Integer size);

    Map<String, Object> getList(Long subjectId, Integer type, Integer onShow, Integer page, Integer size, Integer shId);

    void update(ZpComment comment);

    void create(ZpComment comment, XhyPrincipal requestUser);

    void delete(Long id, Long requestUser);

    void delete(Long id, Long requestUser, Integer shId);

    Map<String, Object> getAlbumComments(Integer shId, Integer albumId, Integer page, Integer size);

    int getCountBySubjectId(Long articleId, Integer type);

    int getWaitAuditCountByShId(Integer shId);

    Map<String, Object> getAuditList(Integer shId, String keyword, Boolean onShow, Integer page, Integer size);

    void deleteBySubjectIdAndType(Integer id, int type);

    void onShow(Long id, Integer onShow);

    void onShow(Long id, Integer onShow, Integer shId);

    ZpComment getById(Long commentId);

    void initAdvise(Integer shId, Integer activityId);

    Map<Long, Integer> getCountBySubjectIds(List<Long> ids, int type);

    /**
     * 根据评论id 查询评论详情
     */
    ZpComment getCommentDetail(Long id);

}
