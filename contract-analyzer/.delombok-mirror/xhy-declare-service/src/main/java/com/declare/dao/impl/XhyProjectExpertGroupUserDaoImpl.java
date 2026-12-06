package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.entity.bo.XhyProjectExpertGroupRecordBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyProjectExpertGroupUser;
import com.declare.entity.bo.XhyProjectExpertGroupUserBo;
import com.declare.mapper.XhyProjectExpertGroupUserMapper;
import com.declare.dao.XhyProjectExpertGroupUserDao;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.List;
import java.util.stream.Collectors;


/**
 * @author
 * @since 2025-09-22
 */
@Service
public class XhyProjectExpertGroupUserDaoImpl extends XhyBaseDaoImpl<XhyProjectExpertGroupUserMapper, XhyProjectExpertGroupUser, XhyProjectExpertGroupUserBo> implements XhyProjectExpertGroupUserDao {

    @Override
    public List<XhyProjectExpertGroupUserBo> getByGroupIds(Integer shId, List<Long> groupIds) {
        LambdaQueryWrapper<XhyProjectExpertGroupUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(XhyProjectExpertGroupUser::getGroupId, groupIds)
                .eq(XhyProjectExpertGroupUser::getShId, shId)
                .eq(XhyProjectExpertGroupUser::getDeleted, 0);
        queryWrapper.orderByDesc(XhyProjectExpertGroupUser::getIsLeader).orderByDesc(XhyProjectExpertGroupUser::getId);
        return selectList(queryWrapper);
    }

    @Override
    public XhyProjectExpertGroupUserBo getLeaderByGroupId(Integer shId, Long groupId) {
        LambdaQueryWrapper<XhyProjectExpertGroupUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhyProjectExpertGroupUser::getGroupId, groupId)
                .eq(XhyProjectExpertGroupUser::getShId, shId)
                .eq(XhyProjectExpertGroupUser::getIsLeader, 1)
                .eq(XhyProjectExpertGroupUser::getDeleted, 0);
        queryWrapper.orderByDesc(XhyProjectExpertGroupUser::getIsLeader).orderByDesc(XhyProjectExpertGroupUser::getId);
        return selectLimitOne(queryWrapper);
    }

    @Override
    public XhyProjectExpertGroupUserBo getByDeclareIdAndUserId(Integer shId, Long userId, Long declareId) {
        LambdaQueryWrapper<XhyProjectExpertGroupUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhyProjectExpertGroupUser::getDeclareId, declareId)
                .eq(XhyProjectExpertGroupUser::getUserId, userId)
                .eq(XhyProjectExpertGroupUser::getShId, shId)
                .eq(XhyProjectExpertGroupUser::getDeleted, 0);
        return selectLimitOne(queryWrapper);
    }

    @Override
    public void deleteByGroupId(Long groupId) {
        LambdaQueryWrapper<XhyProjectExpertGroupUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhyProjectExpertGroupUser::getGroupId, groupId)
                .eq(XhyProjectExpertGroupUser::getDeleted, 0);
        remove(queryWrapper);
    }

    @Override
    public Boolean getIsLeader(Integer shId, Long userId) {
        return !getLeaderGroupByUserId(shId, userId).isEmpty();
    }

    @Override
    public XhyProjectExpertGroupUserBo getLeader(Integer shId, Long groupId) {
        LambdaQueryWrapper<XhyProjectExpertGroupUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhyProjectExpertGroupUser::getGroupId, groupId)
                .eq(XhyProjectExpertGroupUser::getShId, shId)
                .eq(XhyProjectExpertGroupUser::getIsLeader, 1)
                .eq(XhyProjectExpertGroupUser::getDeleted, 0);
        return selectLimitOne(queryWrapper);
    }

    @Override
    public List<Long> getLeaderGroupByUserId(Integer shId, Long userId) {
        LambdaQueryWrapper<XhyProjectExpertGroupUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhyProjectExpertGroupUser::getUserId, userId)
                .eq(XhyProjectExpertGroupUser::getShId, shId)
                .eq(XhyProjectExpertGroupUser::getIsLeader, 1)
                .eq(XhyProjectExpertGroupUser::getDeleted, 0);
        List<XhyProjectExpertGroupUserBo> groupUserBoList = selectList(queryWrapper);
        return groupUserBoList.stream().map(XhyProjectExpertGroupUserBo::getGroupId).collect(Collectors.toList());
    }

    @Override
    public List<XhyProjectExpertGroupUserBo> getList(Integer shId, Long groupId, Long declareId, Long userId){
        return baseMapper.getList(shId, groupId, declareId, userId);
    }

    @Override
    public XhyPage<Long> getUserIdsByPage(Integer shId, Long declareId, Long groupId, Integer page, Integer size){
        XhyPage<Long> xhyPage = new XhyPage<>(page, size);
        baseMapper.getUserIdsByPage(xhyPage, shId, declareId, groupId);
        return xhyPage;
    }

}
