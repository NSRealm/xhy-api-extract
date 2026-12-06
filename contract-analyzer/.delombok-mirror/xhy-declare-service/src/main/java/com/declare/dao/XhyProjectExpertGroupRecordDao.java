package com.declare.dao;

import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyProjectExpertGroupRecord;
import com.declare.entity.bo.XhyProjectExpertGroupRecordBo;
import com.declare.entity.common.XhyBaseDao;

import java.util.List;
import java.util.Map;

/**
 * @author
 * @since 2025-09-23
 */
public interface XhyProjectExpertGroupRecordDao extends XhyBaseDao<XhyProjectExpertGroupRecord, XhyProjectExpertGroupRecordBo> {

    List<Long> getRecordByGroupIds(Integer shId, List<Long> groupIds);

    List<XhyProjectExpertGroupRecordBo> getByRecordIds(Integer shId, List<Long> recordIds);

    List<XhyProjectExpertGroupRecordBo> getRecordList(Integer shId, Long declareId, Long groupId,
                                                      Long projectTypeId, String keyword);

    XhyPage<XhyProjectExpertGroupRecordBo> getRecordPage(Integer shId, Long declareId, Long groupId,
                                                         Integer page, Integer size,
                                                         Long projectTypeId, String keyword);

    XhyProjectExpertGroupRecordBo getByRecordId(Integer shId, Long recordId);

    XhyProjectExpertGroupRecordBo getExistByGroupId(Long groupId);

    Map<Long, String> getGroupNameByRecordIds(Integer shId, List<Long> recordIds);

    XhyPage<XhyProjectExpertGroupRecordBo> getRecordListForAssign(Integer shId, Long declareId, Long groupId, Long projectTypeId,
                                                                  Boolean isAssign, String keyword, List<Long> recordIds, Long nodeId,
                                                                  Integer page, Integer size);

    XhyPage<XhyProjectExpertGroupRecordBo> getRecordPageWithScore(Integer shId, Long declareId, Long groupId, Integer page,
                                                                  Integer size, Long projectTypeId, String keyword, Long nodeId,
                                                                  boolean sortByScore, boolean asc, Long resultTypeId,
                                                                  boolean excludeClosed);
}
