package com.info.dao;

import com.info.entity.bo.XhyHomeHeadlineBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyHomeHeadline;

import java.util.List;

/**
 * @author 
 * @since 2025-04-23
 */
public interface XhyHomeHeadlineDao extends XhyBaseDao<XhyHomeHeadline, XhyHomeHeadlineBo> {

    void deleteByLinkId(String linkId, int type, Integer shId);

    void batchDeleteByLinkId(List<String> linkIds, int type, Integer shId);

    void updatePublishStatusByLinkId(Integer shId, Integer articleId, int type, Integer publishStatus);

    void batchUpdatePublishStatusByLinkId(List<Integer> articleIds, int type, Integer publishStatus);

    XhyPage<XhyHomeHeadlineBo> getPage(Integer shId, Integer online, int page, int size);

    long getOnlineCount(Integer shId);

    long getTotal(Integer shId);

    List<XhyHomeHeadlineBo> getListForWxHome(Integer shId);

    XhyHomeHeadlineBo findByLinkId(Integer shId, String linkId, int type);

    int onlineRecord(List<Long> ids, Integer shId, Integer online);
}
