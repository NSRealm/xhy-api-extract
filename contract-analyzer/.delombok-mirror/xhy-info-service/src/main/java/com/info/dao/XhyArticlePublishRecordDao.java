package com.info.dao;

import com.info.entity.bo.XhyArticlePublishRecordBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyArticlePublishRecord;

import java.util.Date;
import java.util.List;

/**
 * @author 
 * @since 2025-04-23
 */
public interface XhyArticlePublishRecordDao extends XhyBaseDao<XhyArticlePublishRecord, XhyArticlePublishRecordBo> {

    List<XhyArticlePublishRecordBo> getByArticleIds(Integer shId, List<Integer> articleIds);

    void clearTagIdByArticleId(Integer articleId);

    XhyArticlePublishRecordBo getByArticleId(Integer articleId);

    XhyPage<XhyArticlePublishRecordBo> getList(Integer shId, List<Integer> searchArticleIds, Date startTime, Date endTime, Integer page, Integer size);
}
