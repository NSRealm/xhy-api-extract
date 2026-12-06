package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpGroupMapper;
import com.shy.db.dao.ZpGroupUserMapper;
import com.shy.db.dto.GroupUserDto;
import com.shy.db.entity.ZpGroup;
import com.shy.db.entity.ZpGroupUser;
import com.shy.db.service.GroupService;
import com.shy.db.spi.member.MessageGroupUserRowBo;
import com.shy.db.spi.member.MessageGroupUserSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ReceiptSendUserVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/1/11
 * @desc
 */
@Service
public class GroupServiceImpl implements GroupService {

    @Autowired
    private ZpGroupMapper groupMapper;
    @Autowired
    private ZpGroupUserMapper groupUserMapper;
    @Autowired
    private MessageGroupUserSpi messageGroupUserSpi;

    @Override
    public List<ZpGroup> getGroupList(Integer shId, String groupName) {
        ZPExample example = new ZPExample(ZpGroup.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (StringUtils.isNotBlank(groupName)) {
            criteria.andLike("groupName", "%" + groupName + "%");
        }
        example.setOrderByClause("sort_order");
        return groupMapper.selectByExample(example);
    }

    @Override
    public Long createGroup(ZpGroup group) {
        checkGroupName(group.getShId(), group.getGroupName(), group.getId());
        Date now = new Date();
        group.setCreateTime(now);
        group.setUpdateTime(now);
        group.setId(SequenceUtils.getLongSequence());
        group.setSortOrder(groupMapper.getMaxSort(group.getShId()) + 1);
        groupMapper.insertSelective(group);
        return group.getId();
    }

    @Override
    public void updateGroup(ZpGroup group) {
        checkGroupName(group.getShId(), group.getGroupName(), group.getId());
        group.setUpdateTime(new Date());
        if (group.getDeleted() != null && group.getDeleted()) {
            groupMapper.updateByPrimaryKeySelective(group);
        } else {
            List<ZpGroup> groupList = getGroupList(group.getShId(), null);
            Optional<ZpGroup> oldSameSortGroup = groupList.stream()
                    .filter(e -> Objects.equals(e.getSortOrder(), group.getSortOrder())).findFirst();
            if (oldSameSortGroup.isPresent() && !oldSameSortGroup.get().getId().equals(group.getId())) {
                ZpGroup sameSortGroup = oldSameSortGroup.get();
                groupMapper.updateGroupSortByIds(group.getId(), sameSortGroup.getId());
                group.setSortOrder(null);
            }
            groupMapper.updateByPrimaryKeySelective(group);
        }
        if (group.getDeleted() != null && group.getDeleted()) {
            ZpGroup old = groupMapper.selectByPrimaryKey(group.getId());
            groupMapper.updateSortByDelete(old.getShId(), old.getSortOrder());
        }
    }

    @Override
    public void updateGroup(ZpGroup group, Integer shId) {
        // 管理端编辑前先确认分组归属，避免仅凭 id 修改其他协会的分组
        requireGroup(group.getId(), shId);
        group.setShId(shId);
        updateGroup(group);
    }

    /**
     * 校验分组属于当前租户且未删除
     */
    private ZpGroup requireGroup(Long groupId, Integer shId) {
        ZpGroup group = groupMapper.selectByPrimaryKeyWithTenant(groupId, shId);
        if (group == null || Boolean.TRUE.equals(group.getDeleted())) {
            throw new ValidateException("分组不存在！");
        }
        return group;
    }

    private void checkGroupName(Integer shId, String groupName, Long id) {
        ZPExample example = new ZPExample(ZpGroup.class);
        example.or().andEqualTo("shId", shId).andEqualTo("groupName", groupName).andEqualTo("deleted", 0);
        ZpGroup exist = groupMapper.selectByExampleLimitOne(example);
        if (exist != null && !exist.getId().equals(id)) {
            throw new ValidateException("分组名称已存在!");
        }
    }

    @Override
    public Map<String, Object> getGroupUsers(Long groupId) {
        List<ZpGroupUser> groupUsers = groupUserMapper.getGroupUsers(groupId);
        if (groupUsers.isEmpty()) {
            return null;
        }
        return messageGroupUserSpi.buildGroupUsersView(groupUsers.get(0).getShId(), toRowBos(groupUsers));
    }

    @Override
    public Map<String, Object> getGroupUsers(Long groupId, Integer shId) {
        // 管理端先校验分组归属，再查询成员
        requireGroup(groupId, shId);
        return getGroupUsers(groupId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveGroupUser(GroupUserDto groupUserDto) {
        List<Long> deleteIds = groupUserDto.getDeleteIds();
        if (deleteIds != null && !deleteIds.isEmpty()) {
            deleteGroupUserByIds(deleteIds);
        }

        List<ZpGroupUser> addUsers = groupUserDto.getAddGroupUsers();
        if (addUsers == null) {
            addUsers = new ArrayList<>();
        }

        Set<Long> existUserIds = getGroupUserIds(groupUserDto.getGroupId());
        addUsers.removeIf(e -> existUserIds.contains(e.getUserId()));
        if (existUserIds.size() + addUsers.size() > 500) {
            throw new ValidateException("组成员最大人数不能超过500!");
        }

        if (!addUsers.isEmpty()) {
            Date now = new Date();
            addUsers.forEach(user -> {
                user.setId(SequenceUtils.getLongSequence());
                user.setCreateTime(now);
                user.setUpdateTime(now);
            });
            groupUserMapper.batchInsertSelectiveWithoutGeneratedKeys(addUsers);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveGroupUser(GroupUserDto groupUserDto, Integer shId) {
        // 管理端保存前先确认分组归属；成员和删除项都限定在该分组、该租户内
        requireGroup(groupUserDto.getGroupId(), shId);

        List<Long> deleteIds = groupUserDto.getDeleteIds();
        if (deleteIds != null && !deleteIds.isEmpty()) {
            deleteGroupUserByIds(deleteIds, groupUserDto.getGroupId(), shId);
        }

        List<ZpGroupUser> addUsers = groupUserDto.getAddGroupUsers();
        if (addUsers == null) {
            addUsers = new ArrayList<>();
        }

        Set<Long> existUserIds = getGroupUserIds(groupUserDto.getGroupId(), shId);
        addUsers.removeIf(e -> existUserIds.contains(e.getUserId()));
        if (existUserIds.size() + addUsers.size() > 500) {
            throw new ValidateException("组成员最大人数不能超过500!");
        }

        if (!addUsers.isEmpty()) {
            Date now = new Date();
            addUsers.forEach(user -> {
                user.setId(SequenceUtils.getLongSequence());
                user.setGroupId(groupUserDto.getGroupId());
                user.setShId(shId);
                user.setCreateTime(now);
                user.setUpdateTime(now);
            });
            groupUserMapper.batchInsertSelectiveWithoutGeneratedKeys(addUsers);
        }
    }

    private Set<Long> getGroupUserIds(Long groupId) {
        ZPExample example = new ZPExample(ZpGroupUser.class);
        example.or().andEqualTo("groupId", groupId).andEqualTo("deleted", 0);
        example.selectProperties("id", "userId");
        return groupUserMapper.selectByExample(example).stream().map(ZpGroupUser::getUserId).collect(Collectors.toSet());
    }

    private Set<Long> getGroupUserIds(Long groupId, Integer shId) {
        ZPExample example = new ZPExample(ZpGroupUser.class);
        example.or().andEqualTo("groupId", groupId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.selectProperties("id", "userId");
        return groupUserMapper.selectByExample(example).stream().map(ZpGroupUser::getUserId).collect(Collectors.toSet());
    }

    @Override
    public void clearGroup(Long groupId) {
        ZPExample example = new ZPExample(ZpGroupUser.class);
        example.or().andEqualTo("groupId", groupId);
        ZpGroupUser groupUser = new ZpGroupUser();
        groupUser.setDeleted(true);
        groupUser.setUpdateTime(new Date());
        groupUserMapper.updateByExampleSelective(groupUser, example);
    }

    @Override
    public void clearGroup(Long groupId, Integer shId) {
        // 管理端清空前先确认分组归属，并只清理本租户成员
        requireGroup(groupId, shId);
        ZPExample example = new ZPExample(ZpGroupUser.class);
        example.or().andEqualTo("groupId", groupId).andEqualTo("shId", shId);
        ZpGroupUser groupUser = new ZpGroupUser();
        groupUser.setDeleted(true);
        groupUser.setUpdateTime(new Date());
        groupUserMapper.updateByExampleSelective(groupUser, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("unchecked")
    public List<ReceiptSendUserVO> importUser(MultipartFile file, Long groupId, Integer shId) throws IOException {
        // 导入前确认分组属于当前租户
        requireGroup(groupId, shId);
        return (List<ReceiptSendUserVO>) messageGroupUserSpi.importUsersFromExcel(file.getInputStream(), shId);
    }

    private List<MessageGroupUserRowBo> toRowBos(List<ZpGroupUser> groupUsers) {
        return groupUsers.stream().map(e -> {
            MessageGroupUserRowBo row = new MessageGroupUserRowBo();
            row.setId(e.getId());
            row.setShId(e.getShId());
            row.setUserId(e.getUserId());
            row.setMemberId(e.getMemberId());
            return row;
        }).collect(Collectors.toList());
    }

    private void deleteGroupUserByIds(List<Long> deleteIds) {
        ZPExample example = new ZPExample(ZpGroupUser.class);
        example.or().andIn("id", deleteIds);
        ZpGroupUser groupUser = new ZpGroupUser();
        groupUser.setDeleted(true);
        groupUser.setUpdateTime(new Date());
        groupUserMapper.updateByExampleSelective(groupUser, example);
    }

    private void deleteGroupUserByIds(List<Long> deleteIds, Long groupId, Integer shId) {
        ZPExample example = new ZPExample(ZpGroupUser.class);
        example.or().andIn("id", deleteIds).andEqualTo("groupId", groupId).andEqualTo("shId", shId);
        ZpGroupUser groupUser = new ZpGroupUser();
        groupUser.setDeleted(true);
        groupUser.setUpdateTime(new Date());
        groupUserMapper.updateByExampleSelective(groupUser, example);
    }
}
