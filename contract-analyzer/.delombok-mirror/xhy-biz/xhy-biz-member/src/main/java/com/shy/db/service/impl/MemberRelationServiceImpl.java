package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.UserBo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpMemberUserRelationMapper;
import com.shy.db.dao.ZpRelationMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpMemberUserRelation;
import com.shy.db.entity.ZpRelation;
import com.shy.common.event.MemberDeleteEvent;
import com.shy.db.service.MemberRelationService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.UserRelationVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxl
 * @date 2022/4/13
 * @desc
 */
@Service
public class MemberRelationServiceImpl implements MemberRelationService {

    @Autowired
    private ZpRelationMapper relationMapper;
    @Autowired
    private ZpMemberUserRelationMapper userRelationMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberQueryService memberQueryService;

    @Override
    public Map<String, Object> getRelationList(Integer shId, Integer page, Integer size) {
        ZPExample example = new ZPExample(ZpRelation.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("id desc");
        PageHelper.startPage(page, size);
        List<ZpRelation> relations = relationMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", relations);
        map.put("total", ((int) PageInfo.of(relations).getTotal()));
        return map;
    }

    @Override
    public void insertRelation(ZpRelation relation) {
        relation.setUpdateTime(new Date());
        relation.setCreateTime(new Date());
        relationMapper.insertSelective(relation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRelation(ZpRelation relation) {
        // 管理端请求体已由 TenantBodyShIdAdvice 覆盖为登录租户，这里只按该值回查
        Integer shId = relation.getShId();
        if (shId == null) {
            throw new ValidateException("协会ID不能为空！");
        }
        ZpRelation existRelation = relationMapper.selectByPrimaryKeyWithTenant(relation.getId(), shId);
        if (existRelation == null || Boolean.TRUE.equals(existRelation.getDeleted())) {
            throw new ValidateException("关系不存在！");
        }
        relation.setUpdateTime(new Date());
        relationMapper.updateByPrimaryKeySelective(relation);
        if (relation.getDeleted() != null && relation.getDeleted()) {
            deleteUserRelationByRelationId(relation.getId(), shId);
        }
    }

    @Override
    public Map<String, Object> getUserRelations(Integer shId, String keyword, Integer page, Integer size) {
        List<Long> uIds = null;
        if (StringUtils.isNotBlank(keyword)) {
            uIds = userService.getIdsByUsernameOrCompanyName(shId, keyword);
            if (uIds.isEmpty()) {
                return null;
            }
        }
        ZPExample example = new ZPExample(ZpMemberUserRelation.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (uIds != null) {
            Example.Criteria criteria = example.and();
            criteria.orIn("r1", uIds);
            criteria.orIn("r2", uIds);
        }
        example.setOrderByClause("id desc");
        PageHelper.startPage(page, size);
        List<ZpMemberUserRelation> userRelations = userRelationMapper.selectByExample(example);
        if (userRelations.isEmpty()) {
            return null;
        }
        setData(userRelations, null, shId);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", userRelations);
        map.put("total", ((int) PageInfo.of(userRelations).getTotal()));
        return map;
    }

    @Override
    public void deleteUserRelation(Long id, Integer shId) {
        // 删除绑定关系前按租户回查，防止用别家关系 id 直接逻辑删除
        if (shId == null) {
            throw new ValidateException("协会ID不能为空！");
        }
        ZpMemberUserRelation userRelation = userRelationMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (userRelation == null || Boolean.TRUE.equals(userRelation.getDeleted())) {
            throw new ValidateException("会员关系不存在！");
        }
        userRelationMapper.logicDeleteById(id);
    }

    @Override
    public List<UserRelationVO> getUserRelationsByUserId(Long userId, Integer shId) {
        ZPExample example = new ZPExample(ZpMemberUserRelation.class);
        example.createCriteria().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        Example.Criteria criteria = example.and();
        criteria.orEqualTo("r1", userId);
        criteria.orEqualTo("r2", userId);
        List<ZpMemberUserRelation> userRelations = userRelationMapper.selectByExample(example);
        if (userRelations.isEmpty()) {
            return null;
        }
        setData(userRelations, userId, shId);

        return userRelations.stream().map(e -> {
            UserRelationVO vo = new UserRelationVO();
            if (e.getR2().equals(userId) && StringUtils.isNotBlank(e.getR1Name())) {
                vo.setRelationName(e.getR1Name());
                vo.setJobName(e.getR1Job());
                vo.setUsername(e.getR1User());
                vo.setUserId(e.getR1());
            } else if (e.getR1().equals(userId) && StringUtils.isNotBlank(e.getR2Name())) {
                vo.setRelationName(e.getR2Name());
                vo.setJobName(e.getR2Job());
                vo.setUsername(e.getR2User());
                vo.setUserId(e.getR2());
            } else {
                return null;
            }
            vo.setOwnerAvatar(e.getOwnerAvatar());
            vo.setGender(e.getGender());
            return vo;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public void createUserRelation(ZpMemberUserRelation relation) {
        // 关系 id 也必须属于当前租户，避免把本协会会员挂到别家的关系上
        if (relation.getRelationId() != null && relation.getShId() != null) {
            ZpRelation relationConfig = relationMapper.selectByPrimaryKeyWithTenant(relation.getRelationId(), relation.getShId());
            if (relationConfig == null || Boolean.TRUE.equals(relationConfig.getDeleted())) {
                throw new ValidateException("关系不存在！");
            }
        }
        relation.setCreateTime(new Date());
        relation.setUpdateTime(new Date());
        relation.setId(SequenceUtils.getLongSequence());
        userRelationMapper.insertSelective(relation);
    }

    private void setData(List<ZpMemberUserRelation> userRelations, Long userId, Integer shId) {
        List<Integer> relationIds = userRelations.stream().map(ZpMemberUserRelation::getRelationId).distinct().collect(Collectors.toList());
        Map<Integer, ZpRelation> relationMap = getRelationsByIds(relationIds, shId);
        List<Long> userIds = userRelations.stream().flatMap(e -> Stream.of(e.getR1(), e.getR2())).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = memberUserService.getByIdsWithMemberInfo(userIds);
        userRelations.forEach(e -> {
            ZpRelation relation = relationMap.get(e.getRelationId());
            if (relation == null) {
                return;
            }
            e.setR1Name(relation.getR1());
            e.setR2Name(relation.getR2());
            e.setRelationName(relation.getRelationName());
            XhyUser u1 = userMap.getOrDefault(e.getR1(), new XhyUser());
            e.setR1Job(u1.getJobName());
            e.setR1User(u1.getUsername());
            XhyUser u2 = userMap.getOrDefault(e.getR2(), new XhyUser());
            e.setR2Job(u2.getJobName());
            e.setR2User(u2.getUsername());
            if (userId != null) {
                e.setOwnerAvatar(userId.equals(u1.getId()) ? u2.getOwnAvatar() : u1.getOwnAvatar());
                e.setGender(userId.equals(u1.getId()) ? u2.getGender() : u1.getGender());
            }
        });
    }

    private Map<Integer, ZpRelation> getRelationsByIds(List<Integer> relationIds, Integer shId) {
        ZPExample example = new ZPExample(ZpRelation.class);
        Example.Criteria criteria = example.or().andIn("id", relationIds);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        return relationMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpRelation::getId, e -> e));
    }

    private void deleteUserRelationByRelationId(Integer rId, Integer shId) {
        ZPExample example = new ZPExample(ZpMemberUserRelation.class);
        Example.Criteria criteria = example.or().andEqualTo("relationId", rId);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        ZpMemberUserRelation userRelation = new ZpMemberUserRelation();
        userRelation.setDeleted(true);
        userRelation.setUpdateTime(new Date());
        userRelationMapper.updateByExampleSelective(userRelation, example);
    }

    @EventListener({MemberDeleteEvent.class})
    public void deleteUserRelationByMemberId(MemberDeleteEvent event) {
        XhyMember member = memberQueryService.getById(event.getMemberId());
        if (member == null) {
            return;
        }
        ZPExample example = new ZPExample(ZpMemberUserRelation.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", member.getShId());
        criteria.andEqualTo("r1", member.getUserId());
        example.or().andEqualTo("shId", member.getShId()).andEqualTo("r2", member.getUserId());
        ZpMemberUserRelation userRelation = new ZpMemberUserRelation();
        userRelation.setDeleted(true);
        userRelation.setUpdateTime(new Date());
        userRelationMapper.updateByExampleSelective(userRelation, example);
    }

}
