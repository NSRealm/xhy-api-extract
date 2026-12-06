package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.shy.common.bo.StatRange;
import com.shy.common.vo.FieldStatVo;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CallerStackUtil;
import com.shy.db.dao.XhyCompanyPoolMapper;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.UserQueryService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UserQueryServiceImpl implements UserQueryService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserQueryServiceImpl.class);
    @Autowired
    private XhyUserMapper userMapper;
    @Autowired
    private XhyCompanyPoolMapper companyPoolMapper;

    @Override
    public XhyUser getById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userMapper.selectByPrimaryKey(userId);
    }

    @Override
    public XhyUser getByIdAndShId(Long userId, Integer shId) {
        if (userId == null) {
            return null;
        }
        return userMapper.selectByPrimaryKeyWithTenant(userId, shId);
    }

    @Override
    public Map<Long, XhyUser> getByIds(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return new HashMap<>(0);
        }
        // 分批查后合并（去重/批大小/告警由 BatchExecutor 内部处理），避免超长 IN 触发全表扫
        return BatchExecutor.batchMap(log, userIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            ZPExample example = new ZPExample(XhyUser.class);
            example.or().andIn("id", batch);
            return userMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyUser::getId, e -> e, (a, b) -> a, LinkedHashMap::new));
        });
    }

    @Override
    public Map<Long, XhyUser> getByIds(List<Long> userIds, Integer shId) {
        if (CollUtil.isEmpty(userIds)) {
            return new HashMap<>(0);
        }
        // 租户条件下推 SQL，避免按 userId 批量读到其他协会用户
        return BatchExecutor.batchMap(log, userIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            ZPExample example = new ZPExample(XhyUser.class);
            example.or().andIn("id", batch).andEqualTo("shId", shId);
            return userMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyUser::getId, e -> e, (a, b) -> a, LinkedHashMap::new));
        });
    }

    @Override
    public List<XhyUser> getListByIds(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return new ArrayList<>(0);
        }
        return BatchExecutor.batch(log, userIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            ZPExample example = new ZPExample(XhyUser.class);
            example.or().andIn("id", batch);
            return userMapper.selectByExample(example);
        });
    }

    @Override
    public XhyUser getExistMobile(Integer shId, String mobile, Long excludeUserId) {
        if (StringUtils.isBlank(mobile)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyUser.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("mobile", mobile);
        if (excludeUserId != null) {
            criteria.andNotEqualTo("id", excludeUserId);
        }
        return userMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyUser getOneByMobileWithoutMemberInfo(Integer shId, String mobile) {
        if (StringUtils.isBlank(mobile)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("mobile", mobile).andEqualTo("deleted", 0);
        return userMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<String, XhyUser> getByMobiles(Integer shId, List<String> mobiles) {
        return getListByMobiles(shId, mobiles).stream().collect(Collectors.toMap(XhyUser::getMobile, e -> e, (a, b) -> a));
    }

    @Override
    public List<XhyUser> getListByMobiles(Integer shId, List<String> mobiles) {
        if (CollUtil.isEmpty(mobiles)) {
            return new ArrayList<>(0);
        }
        return BatchExecutor.batch(log, mobiles, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            ZPExample example = new ZPExample(XhyUser.class);
            example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("mobile", batch);
            return userMapper.selectByExample(example);
        });
    }

    @Override
    public List<XhyUser> findByEmail(Integer shId, String email) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("email", email).andEqualTo("deleted", 0);
        return userMapper.selectByExample(example);
    }

    @Override
    public XhyUser getOneByIdCard(Integer shId, String idCard) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("idCard", idCard).andEqualTo("deleted", 0);
        return userMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<String, XhyUser> getByIdCards(Integer shId, List<String> idCardList) {
        if (CollUtil.isEmpty(idCardList)) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyUser.class);
        example.and().andIn("idCard", idCardList).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return userMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyUser::getIdCard, e -> e, (a, b) -> a));
    }

    @Override
    public List<XhyUser> listUsersByKeyword(Integer shId, String keyword) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("username", "%" + keyword + "%");
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("mobile", "%" + keyword + "%");
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("idCard", "%" + keyword + "%");
        PageHelper.startPage(1, 20);
        List<XhyUser> userList = userMapper.selectByExample(example);
        if (userList.isEmpty()) {
            return null;
        }
        return userList;
    }

    @Override
    public List<Long> getIdsByUsernameOrCompanyName(Integer shId, String keyword) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("username", "%" + keyword + "%");
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("companyName", "%" + keyword + "%");
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("mobile", "%" + keyword + "%");
        return userMapper.selectByExample(example).stream().map(XhyUser::getId).collect(Collectors.toList());
    }

    @Override
    public List<Long> getIdsByUsername(Integer shId, String keyword) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andLike("username", "%" + keyword + "%");
        return userMapper.selectByExample(example).stream().map(XhyUser::getId).collect(Collectors.toList());
    }

    @Override
    public List<XhyUser> searchUser(Integer shId, Integer type, String searchText, Integer limit) {
        ZPExample example = new ZPExample(XhyUser.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (type == 1) {
            criteria.andLike("username", "%" + searchText + "%");
        } else if (type == 3) {
            criteria.andLike("mobile", "%" + searchText + "%");
        } else if (type == 0) {
            example.and().andLike("username", "%" + searchText + "%").orLike("companyName", "%" + searchText + "%").orLike("mobile", "%" + searchText + "%");
        } else if (type == 4) {
            example.and().andLike("username", "%" + searchText + "%").orLike("mobile", "%" + searchText + "%");
        }
        PageHelper.startPage(1, limit);
        return userMapper.selectByExample(example);
    }

    @Override
    public List<XhyUser> getCompanyUser(Integer shId, Long companyId, String keyword) {
        ZPExample example = new ZPExample(XhyUser.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
        if (StringUtils.isNotBlank(keyword)) {
            criteria.andLike("username", "%" + keyword + "%");
        }
        example.setOrderByClause("create_time desc,id");
        return userMapper.selectByExample(example);
    }

    @Override
    public List<XhyUser> getCompanyEmployeeList(Integer shId, Long companyId, Boolean authStatus) {
        ZPExample example = new ZPExample(XhyUser.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("companyId", companyId).andEqualTo("deleted", 0);
        // authStatus 为 null 表示「认证 + 非认证都取」；为 true/false 才按认证状态过滤。
        if (authStatus != null) {
            criteria.andEqualTo("authStatus", Boolean.TRUE.equals(authStatus) ? 1 : 0);
        }
        return userMapper.selectByExample(example);
    }

    @Override
    public List<XhyUser> getByCompanyNameAndPoliticGroup(Integer shId, String companyName, String politicGroup) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("companyName", companyName).andEqualTo("politicGroup", politicGroup).andEqualTo("deleted", 0);
        return userMapper.selectByExample(example);
    }

    @Override
    public List<FieldStatVo> ageStat(Integer shId, List<Long> userIds) {
        Map<Long, XhyUser> userMap = getByIds(userIds);
        List<StatRange> ranges = StatRange.userAgeRanges();
        Map<StatRange, Integer> rangeCounts = new HashMap<>();
        ranges.forEach(e -> rangeCounts.put(e, 0));
        for (XhyUser user : userMap.values()) {
            for (StatRange range : ranges) {
                if (range.isInRange(user.age())) {
                    rangeCounts.compute(range, (k, count) -> count + 1);
                    break;
                }
            }
        }
        String unit = "岁";
        return rangeCounts.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(e -> {
            FieldStatVo statVo = new FieldStatVo();
            statVo.setName(e.getKey().getRangeName(unit));
            statVo.setValue(e.getValue());
            return statVo;
        }).collect(Collectors.toList());
    }

    @Override
    public String getAssociatedCompanyName(Integer shId, Long userId) {
        XhyUser user = getById(userId);
        if (user == null) {
            throw new ValidateException("用户信息异常！");
        }
        Long companyId = user.getCompanyId();
        if (companyId == null || Objects.equals(companyId, 0L)) {
            return user.getCompanyName();
        }
        XhyCompany company = companyPoolMapper.selectByPrimaryKey(companyId);
        if (company == null || StringUtils.isBlank(company.getCompanyName())) {
            return user.getCompanyName();
        }
        return company.getCompanyName();
    }

    @Override
    public Long getAssociatedCompanyId(Integer shId, Long userId) {
        XhyUser user = getById(userId);
        if (user == null) {
            throw new ValidateException("用户信息异常！");
        }
        return user.getCompanyId();
    }

    @Override
    public Integer statUserData(Integer shId, String startDate, String endDate) {
        return userMapper.statUserData(shId, startDate, endDate);
    }

    @Override
    public Map<Long, XhyUser> getReceptionInfoByCompanyIds(Integer shId, List<Long> companyIds) {
        if (CollUtil.isEmpty(companyIds)) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyUser.class);
        example.createCriteria().andIn("companyId", companyIds).andEqualTo("deleted", 0).andEqualTo("shId", shId).andEqualTo("reception", true);
        return userMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyUser::getCompanyId, e -> e, (e1, e2) -> e1));
    }
}
