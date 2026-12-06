package com.declare.dao;

import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyProjectExpertGroupUser;
import com.declare.entity.bo.XhyProjectExpertGroupUserBo;
import com.declare.entity.common.XhyBaseDao;

import java.util.List;

/**
 * @author
 * @since 2025-09-22
 */
public interface XhyProjectExpertGroupUserDao extends XhyBaseDao<XhyProjectExpertGroupUser, XhyProjectExpertGroupUserBo> {

    List<XhyProjectExpertGroupUserBo> getByGroupIds(Integer shId, List<Long> groupIds);

    XhyProjectExpertGroupUserBo getLeaderByGroupId(Integer shId, Long groupId);

    XhyProjectExpertGroupUserBo getByDeclareIdAndUserId(Integer shId, Long userId, Long declareId);

    void deleteByGroupId(Long groupId);

    Boolean getIsLeader(Integer shId, Long userId);

    XhyProjectExpertGroupUserBo getLeader(Integer shId, Long groupId);

    List<Long> getLeaderGroupByUserId(Integer shId, Long userId);

    List<XhyProjectExpertGroupUserBo> getList(Integer shId, Long groupId, Long declareId, Long userId);

    XhyPage<Long> getUserIdsByPage(Integer shId, Long declareId, Long groupId, Integer page, Integer size);
}
