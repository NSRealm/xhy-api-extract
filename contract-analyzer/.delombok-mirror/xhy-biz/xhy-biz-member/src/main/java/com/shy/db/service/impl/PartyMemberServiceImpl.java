package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.UserBo;
import com.shy.common.itfc.SortDragEnable;
import com.shy.db.dao.ZpPartyMemberMapper;
import com.shy.db.entity.ZpPartyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.PartyMemberService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/4/22
 */
@Service
public class PartyMemberServiceImpl implements PartyMemberService, SortDragEnable {

    @Autowired
    private ZpPartyMemberMapper partyMemberMapper;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private UserService userService;

    @Override
    public List<ZpPartyMember> getList(Integer shId) {
        ZPExample example = new ZPExample(ZpPartyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        example.selectProperties("id", "shId", "userId", "thumbImg", "partyJob", "sortOrder", "createTime");
        List<ZpPartyMember> members = partyMemberMapper.selectByExample(example);
        if (members.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> userIds = members.stream().map(ZpPartyMember::getUserId).collect(Collectors.toList());
        Map<Long, UserBo> userMap = toUserBoMap(memberUserService.getByIdsWithMemberInfo(userIds));
        members.forEach(e -> {
            UserBo user = userMap.getOrDefault(e.getUserId(), new UserBo());
            e.setCompanyName(user.getCompanyName());
            e.setUsername(user.getUsername());
        });
        return members;
    }

    @Override
    public void insert(ZpPartyMember partyMember) {
        // 党组成员与用户必须属于同一协会，避免把其他协会的用户挂到本协会
        requireUser(partyMember.getUserId(), partyMember.getShId());
        ZpPartyMember member = getByUserId(partyMember.getUserId(), partyMember.getShId());
        if (member != null) {
            throw new ValidateException("该会员已是党组成员，请勿重新添加！");
        }
        int maxSort = partyMemberMapper.getMaxSort(partyMember.getShId());
        partyMember.setSortOrder(maxSort + 1);
        partyMember.setCreateTime(new Date());
        partyMember.setUpdateTime(partyMember.getCreateTime());
        partyMemberMapper.insertSelective(partyMember);
    }

    @Override
    public void update(ZpPartyMember member) {
        // 编辑前按 id + sh_id 校验归属，并确认新用户仍属于同一协会
        ZpPartyMember exist = partyMemberMapper.selectByPrimaryKeyWithTenant(member.getId(), member.getShId());
        if (exist == null || Boolean.TRUE.equals(exist.getDeleted())) {
            throw new ValidateException("未找到党组成员信息！");
        }
        requireUser(member.getUserId(), member.getShId());
        member.setUpdateTime(new Date());
        partyMemberMapper.updateByPrimaryKeySelective(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id, Integer shId) {
        // 删除前按 id + sh_id 校验，避免跨协会删除党组成员
        ZpPartyMember partyMember = partyMemberMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (partyMember == null || Boolean.TRUE.equals(partyMember.getDeleted())) {
            throw new ValidateException("未找到党组成员信息！");
        }
        partyMemberMapper.logicDeleteById(id);
        partyMemberMapper.updateSortByDelete(partyMember.getShId(), partyMember.getSortOrder());
    }

    @Override
    public ZpPartyMember getDetail(Integer id) {
        return getDetail(id, null);
    }

    @Override
    public ZpPartyMember getDetail(Integer id, Integer shId) {
        ZpPartyMember member = shId == null
                ? partyMemberMapper.selectByPrimaryKey(id)
                : partyMemberMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (member == null || Boolean.TRUE.equals(member.getDeleted())) {
            throw new ValidateException("参数值错误，未找到成员信息！");
        }
        UserBo user = toUserBo(requireUser(member.getUserId(), member.getShId()));
        member.setCompanyName(user.getCompanyName());
        member.setUsername(user.getUsername());
        return member;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        // 移动前先校验党组成员归属，再仅重排本协会的列表
        ZpPartyMember partyMember = partyMemberMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (partyMember == null || Boolean.TRUE.equals(partyMember.getDeleted())) {
            throw new ValidateException("未找到党组成员信息！");
        }
        List<ZpPartyMember> list = getList(partyMember.getShId());
        arrangeSort(list, sortOrder, id);
        partyMemberMapper.batchUpdateSelective(list);
    }

    @Override
    public void batchUpdate(List<ZpPartyMember> list) {
        partyMemberMapper.batchUpdateSelective(list);
    }

    private ZpPartyMember getByUserId(Long userId, Integer shId) {
        ZPExample example = new ZPExample(ZpPartyMember.class);
        example.or().andEqualTo("userId", userId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return partyMemberMapper.selectByExampleLimitOne(example);
    }

    /**
     * 党组成员关联的用户必须存在且与当前协会一致。
     */
    private XhyUser requireUser(Long userId, Integer shId) {
        XhyUser user = userService.getById(userId);
        if (user == null) {
            throw new ValidateException("未找到成员的用户信息！");
        }
        if (!Objects.equals(user.getShId(), shId)) {
            throw new ValidateException("成员不属于当前协会！");
        }
        return user;
    }

    private UserBo toUserBo(XhyUser user) {
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(user, bo);
        return bo;
    }

    private Map<Long, UserBo> toUserBoMap(Map<Long, XhyUser> users) {
        if (users == null || users.isEmpty()) {
            return Collections.emptyMap();
        }
        return users.entrySet().stream()
                .filter(e -> e.getValue() != null)
                .collect(Collectors.toMap(Map.Entry::getKey, e -> toUserBo(e.getValue()), (a, b) -> a));
    }

}
