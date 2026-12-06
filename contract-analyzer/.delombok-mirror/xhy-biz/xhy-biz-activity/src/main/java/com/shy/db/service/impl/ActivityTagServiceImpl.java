package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.google.common.collect.Lists;
import com.shy.common.dto.AcitivityTagDto;
import com.shy.common.enums.ActivityTagTypeEnum;
import com.shy.common.enums.Constants;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.spi.activity.TagInfoInclude;
import com.shy.db.dao.TkActivityTagMapper;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.dao.XhySignUserTagMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkActivityTag;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhySignUserTag;
import com.shy.db.service.ActivityTagService;
import com.shy.db.service.JobService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/18
 */
@Service
public class ActivityTagServiceImpl implements ActivityTagService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActivityTagServiceImpl.class);
    @Autowired
    private TkActivityTagMapper tagMapper;
    @Autowired
    private JobService jobService;
    @Autowired
    private XhySignUserTagMapper userTagMapper;
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    // 报名人标签两行写改走 mapper-only 写支撑（#4049 断环：不再注入 SignUpUserService 门面）
    @Resource
    private SignUpUserWriteSupport signUpUserWriteSupport;
    @Autowired
    private XhyActivityMapper activityMapper;

    @Override
    public List<TkActivityTag> getList(int shId, Integer type) {
        ZPExample example = new ZPExample(TkActivityTag.class);
        example.or().andEqualTo("deleted", 0).andEqualTo("type", type).andIn("shId", Arrays.asList(0, shId));
        example.setOrderByClause(" sort_order , create_time desc");
        List<TkActivityTag> tags = tagMapper.selectByExample(example);
        //活动类型标签 则获取关联活动数量
        if (ActivityTagTypeEnum.ACTIVITY_TAG_TYPE_CATEGORY.getKey() == type) {
            countActivityNum(tags, shId);
        }
        return tags;
    }

    /**
     * 获取标签关联的活动数量
     */
    private void countActivityNum(List<TkActivityTag> tags, Integer shId) {
        if (CollectionUtils.isEmpty(tags)) {
            return;
        }
        //获取所有已使用的标签
        // 与 ActivityService.getTagsByShId 等价：同一 mapper 方法直查（解开 ActivityTagService ⇄ ActivityService 环，#4049 环2）
        List<String> usedTags = activityMapper.getTagsByShId(shId);
        //统计各标签使用频次
        Map<String, Integer> countMap = usedTags.stream().map(e -> e.split(",")).flatMap(Arrays::stream).collect(Collectors.groupingBy(e -> e, Collectors.reducing(0, e -> 1, Integer::sum)));
        //赋值给标签对象
        for (TkActivityTag tag : tags) {
            tag.setActivityNum(countMap.getOrDefault(tag.getTagName(), 0));
        }
        //根据数量排序
        tags.sort((o1, o2) -> o2.getActivityNum().compareTo(o1.getActivityNum()));
    }

    @Override
    public int updateActivityTagById(TkActivityTag record, Integer shId) {
        if (record == null || record.getId() == null) {
            throw new ValidateException("标签不存在！");
        }
        TkActivityTag existTag = tagMapper.selectByPrimaryKey(record.getId());
        if (existTag == null || Boolean.TRUE.equals(existTag.getDeleted())) {
            throw new ValidateException("标签不存在！");
        }
        // 0 是系统默认标签，任何协会都不能修改
        if (Objects.equals(existTag.getShId(), 0)) {
            throw new ValidateException("默认标签不能修改");
        }
        // 只能修改当前登录协会自己的标签
        if (!Objects.equals(existTag.getShId(), shId)) {
            throw new ValidateException("标签不存在！");
        }
        record.setShId(shId);
        return tagMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int deleteLogic(Integer shId, Long id) {
        TkActivityTag existTag = tagMapper.selectByPrimaryKey(id);
        if (existTag == null || Boolean.TRUE.equals(existTag.getDeleted())) {
            throw new ValidateException("标签不存在！");
        }
        // 0 是系统默认标签，任何协会都不能删除
        if (Objects.equals(existTag.getShId(), 0)) {
            throw new ValidateException("默认标签不能删除");
        }
        if (!Objects.equals(existTag.getShId(), shId)) {
            throw new ValidateException("标签不存在！");
        }
        return tagMapper.logicDeleteById(id);
    }

    @Override
    public int addTag(TkActivityTag record) {
        record.setId(SequenceUtils.getLongSequence());
        record.setSortOrder(getTagCount(record.getShId(), record.getType()) + 1);
        return tagMapper.insertSelective(record);
    }

    private Integer getTagCount(Integer shId, Integer type) {
        ZPExample example = new ZPExample(TkActivityTag.class);
        example.or().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("deleted", 0);
        return tagMapper.selectCountByExample(example);
    }

    @Override
    public TkActivityTag getById(Long tagId) {
        return tagMapper.selectByPrimaryKey(tagId);
    }

    @EventListener(ChamberInitEvent.class)
    public void initActivityTag(ChamberInitEvent event) {
        syncJob(event.getChamberBo().getId());
    }

    /**
     * 自动根据职务生成标签
     *
     * @param shId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncJob(Integer shId) {
        //查找总会职务
        List<TKJob> jobs = jobService.findByShId(shId, 0, 1);
        List<TkActivityTag> tags = getList(shId, 2);
        //获取数据库已有职务标签，用于比较
        Map<Integer, TkActivityTag> tagMap = tags.stream().filter(e -> e.getJobId() != null).collect(Collectors.toMap(TkActivityTag::getJobId, e -> e));
        List<TkActivityTag> updateList = jobs.stream().filter(e -> tagMap.containsKey(e.getId())).map(e -> {
            TkActivityTag activityTag = tagMap.get(e.getId());
            activityTag.setTagName(e.getJobName());
            activityTag.setUpdateTime(new Date());
            return activityTag;
        }).collect(Collectors.toList());
        if (!updateList.isEmpty()) {
            tagMapper.batchUpdateSelective(updateList);
        }
        List<TkActivityTag> addList = jobs.stream().filter(e -> !tagMap.containsKey(e.getId())).map(e -> {
            TkActivityTag activityTag = new TkActivityTag();
            activityTag.setId(SequenceUtils.getLongSequence());
            activityTag.setJobId(e.getId());
            activityTag.setSortOrder(e.getSortOrder());
            activityTag.setShId(shId);
            activityTag.setCreateTime(new Date());
            activityTag.setUpdateTime(new Date());
            activityTag.setTagName(e.getJobName());
            activityTag.setType(2);
            return activityTag;
        }).collect(Collectors.toList());
        if (!addList.isEmpty()) {
            tagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
        }
        Set<Integer> jobIds = jobs.stream().map(TKJob::getId).collect(Collectors.toSet());
        List<Long> deleteIds = tagMap.values().stream().filter(e -> !jobIds.contains(e.getJobId())).map(TkActivityTag::getId).collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            ZPExample example = new ZPExample(TkActivityTag.class);
            example.or().andIn("id", deleteIds);
            TkActivityTag record = new TkActivityTag();
            record.setDeleted(true);
            record.setUpdateTime(new Date());
            tagMapper.updateByExampleSelective(record, example);
        }
    }

    /**
     * 根据前端顺序重新排序
     */
    @Override
    public void saveTagSort(List<TkActivityTag> list, Integer shId) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (TkActivityTag tag : list) {
            if (tag == null || tag.getId() == null) {
                throw new ValidateException("标签不存在！");
            }
            TkActivityTag existTag = tagMapper.selectByPrimaryKey(tag.getId());
            if (existTag == null || Boolean.TRUE.equals(existTag.getDeleted())) {
                throw new ValidateException("标签不存在！");
            }
            // 排序只能改当前协会自己的标签，避免借 id 改到默认标签或其他协会
            if (Objects.equals(existTag.getShId(), 0) || !Objects.equals(existTag.getShId(), shId)) {
                throw new ValidateException("标签不存在！");
            }
            tag.setShId(shId);
        }
        tagMapper.batchUpdateSelective(list);
    }

    @Override
    public TkActivityTag findByJobId(Integer shId, Integer jobId) {
        ZPExample example = new ZPExample(TkActivityTag.class);
        example.or().andEqualTo("deleted", 0).andEqualTo("shId", shId).andEqualTo("jobId", jobId);
        return tagMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void setTagInfo(List<? extends TagInfoInclude> list) {
        List<Long> signUserIds = list.stream().map(TagInfoInclude::selfSignUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (signUserIds.isEmpty()) {
            return;
        }
        List<XhySignUserTag> userTagList = getSignUserTagBySignUserIds(signUserIds);
        List<Long> tagIds = userTagList.stream().map(XhySignUserTag::getTagId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, TkActivityTag> tagMap = getByIds(tagIds);
        TkActivityTag defaultTag = new TkActivityTag();
        defaultTag.setTagName("");
        defaultTag.setSortOrder(Constants.MEMBER_DEFAULT_SORT_VAL);
        Map<Long, List<Long>> userTagIds = userTagList.stream().filter(e -> e.getTagId() != null).collect(Collectors.groupingBy(XhySignUserTag::getSignUserId, Collectors.mapping(XhySignUserTag::getTagId, Collectors.toList())));
        list.forEach(e -> {
            List<Long> tagId = userTagIds.get(e.selfSignUserId());
            e.putTagIds(tagId);
            if (tagId == null) {
                e.putTagName(defaultTag.getTagName());
            } else {
                e.putTagName(tagId.stream().sorted(Comparator.comparing(t -> tagMap.getOrDefault(t, defaultTag).getSortOrder())).map(t -> tagMap.getOrDefault(t, defaultTag).getTagName()).collect(Collectors.joining(",")));
            }
        });
    }

    @Override
    public void updateUserTag(XhySignUpUser signUpUser) {
        List<Long> tagIds = signUpUser.getTagIds();
        if (tagIds == null || tagIds.isEmpty()) {
            deleteUserTagBySignUserId(signUpUser.getId());
        } else {
            Date now = new Date();
            List<XhySignUserTag> exist = getSignUserTagBySignUserId(signUpUser.getId());
            Set<Long> existTagIds = exist.stream().map(XhySignUserTag::getTagId).collect(Collectors.toSet());
            //需要新增的标签
            List<XhySignUserTag> addList = tagIds.stream().filter(e -> e != null && !existTagIds.contains(e)).map(e -> {
                XhySignUserTag tag = new XhySignUserTag();
                tag.setTagId(e);
                tag.setShId(signUpUser.getShId());
                tag.setId(SequenceUtils.getLongSequence());
                tag.setSignUserId(signUpUser.getId());
                tag.setCreateTime(now);
                tag.setUpdateTime(now);
                return tag;
            }).collect(Collectors.toList());
            if (!addList.isEmpty()) {
                userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
            }
            //需要删除的标签
            List<Long> deleteIds = exist.stream().filter(e -> !tagIds.contains(e.getTagId())).map(XhySignUserTag::getId).collect(Collectors.toList());
            if (!deleteIds.isEmpty()) {
                ZPExample example = new ZPExample(XhySignUserTag.class);
                example.and().andIn("id", deleteIds);
                XhySignUserTag tag = new XhySignUserTag();
                tag.setDeleted(true);
                tag.setUpdateTime(now);
                userTagMapper.updateByExampleSelective(tag, example);
            }
        }
        //冗余排序最靠前的tag
        Long minTagId = getMinTagId(tagIds);
        signUpUser.setTagId(minTagId);
    }

    @Override
    public Map<Long, TkActivityTag> getByIds(List<Long> tagIds) {
        if (tagIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(TkActivityTag.class);
        example.or().andIn("id", tagIds).andEqualTo("deleted", 0);
        return tagMapper.selectByExample(example).stream().collect(Collectors.toMap(TkActivityTag::getId, e -> e));
    }

    private Long getMinTagId(List<Long> tagIds) {
        if (tagIds == null) {
            return 0L;
        }
        tagIds = new ArrayList<>(tagIds);
        tagIds.removeIf(Objects::isNull);
        if (tagIds.isEmpty()) {
            return 0L;
        }
        if (tagIds.size() == 1) {
            return tagIds.get(0);
        }
        ZPExample example = new ZPExample(TkActivityTag.class);
        example.or().andIn("id", tagIds).andEqualTo("deleted", 0);
        List<TkActivityTag> activityTags = tagMapper.selectByExample(example);
        TkActivityTag activityTag = activityTags.stream().min(Comparator.comparing(TkActivityTag::getSortOrder)).orElse(null);
        if (activityTag == null) {
            log.error("=======未找到排序最靠前的tagId:{}", tagIds);
        }
        return activityTag == null ? 0L : activityTag.getId();
    }

    private List<XhySignUserTag> getSignUserTagBySignUserId(Long signUserId) {
        ZPExample example = new ZPExample(XhySignUserTag.class);
        example.or().andEqualTo("signUserId", signUserId).andEqualTo("deleted", 0);
        return userTagMapper.selectByExample(example);
    }

    private void deleteUserTagBySignUserId(Long signUserId) {
        ZPExample example = new ZPExample(XhySignUserTag.class);
        example.or().andEqualTo("signUserId", signUserId);
        XhySignUserTag tag = new XhySignUserTag();
        tag.setDeleted(true);
        tag.setUpdateTime(new Date());
        userTagMapper.updateByExampleSelective(tag, example);
    }

    private List<XhySignUserTag> getSignUserTagBySignUserIds(List<Long> signUserIds) {
        return getSignUserTagBySignUserIds(null, signUserIds);
    }

    private List<XhySignUserTag> getSignUserTagBySignUserIds(Integer shId, List<Long> signUserIds) {
        ZPExample example = new ZPExample(XhySignUserTag.class);
        example.or().andIn("signUserId", signUserIds).andEqualTo("deleted", 0);
        if (shId != null) {
            example.and().andEqualTo("shId", shId);
        }
        return userTagMapper.selectByExample(example);
    }

    private List<XhySignUserTag> getBySignUserIdsAndTag(Integer shId, List<Long> signUserIds, Long tagId) {
        ZPExample example = new ZPExample(XhySignUserTag.class);
        example.or().andEqualTo("shId", shId).andIn("signUserId", signUserIds).andEqualTo("tagId", tagId).andEqualTo("deleted", 0);
        return userTagMapper.selectByExample(example);
    }

    /**
     * 校验标签存在且属于当前协会；shId=0 是系统默认标签，可用于所有协会。
     */
    private void requireAvailableTag(Long tagId, Integer shId) {
        if (tagId == null) {
            throw new ValidateException("标签不存在！");
        }
        TkActivityTag tag = tagMapper.selectByPrimaryKey(tagId);
        if (tag == null || Boolean.TRUE.equals(tag.getDeleted()) || !(Objects.equals(tag.getShId(), 0) || Objects.equals(tag.getShId(), shId))) {
            throw new ValidateException("标签不存在！");
        }
    }

    /**
     * 批量打标签前校验报名人员都属于当前协会，避免借 suId 写入其他协会的报名记录。
     */
    private void requireSignUpUsers(List<Long> signUserIds, Integer shId) {
        if (CollectionUtils.isEmpty(signUserIds)) {
            throw new ValidateException("报名人员不能为空！");
        }
        List<Long> idList = signUserIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (idList.isEmpty()) {
            throw new ValidateException("报名人员不能为空！");
        }
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andIn("id", idList).andEqualTo("deleted", 0);
        if (signUpUserMapper.selectCountByExample(example) != idList.size()) {
            throw new ValidateException("报名人员不存在！");
        }
    }

    /**
     * 根据signUserIds查询身份标签，并且取交集
     */
    @Override
    public List<Long> getCommonTags(Integer shId, List<Long> signUserIds) {
        if (CollectionUtils.isEmpty(signUserIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhySignUserTag.class);
        example.or().andEqualTo("shId", shId).andIn("signUserId", signUserIds).andEqualTo("deleted", 0);
        List<XhySignUserTag> list = userTagMapper.selectByExample(example);
        Map<Long, List<Long>> tagMap = list.stream().collect(Collectors.groupingBy(XhySignUserTag::getTagId, Collectors.mapping(XhySignUserTag::getSignUserId, Collectors.toList())));
        return tagMap.keySet().stream().filter(e -> tagMap.get(e).stream().distinct().count() == signUserIds.size()).collect(Collectors.toList());
    }

    @Override
    public void batchAddTags(AcitivityTagDto acitivityTagDto) {
        requireAvailableTag(acitivityTagDto.getTagId(), acitivityTagDto.getShId());
        requireSignUpUsers(acitivityTagDto.getSignUserIds(), acitivityTagDto.getShId());
        List<XhySignUserTag> userTags = getBySignUserIdsAndTag(acitivityTagDto.getShId(), acitivityTagDto.getSignUserIds(), acitivityTagDto.getTagId());
        List<Long> existSignUserIds = userTags.stream().map(XhySignUserTag::getSignUserId).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(existSignUserIds)) {
            acitivityTagDto.getSignUserIds().removeAll(existSignUserIds);
        }
        // 全部已打过该标签时不需要再插入，也避免空 IN 查询
        if (acitivityTagDto.getSignUserIds().isEmpty()) {
            return;
        }
        List<XhySignUserTag> addItems = new ArrayList<>();
        acitivityTagDto.getSignUserIds().forEach(e -> {
            XhySignUserTag addItem = new XhySignUserTag();
            addItem.setSignUserId(e);
            addItem.setTagId(acitivityTagDto.getTagId());
            addItem.setShId(acitivityTagDto.getShId());
            addItem.setId(SequenceUtils.getLongSequence());
            addItem.setCreateTime(new Date());
            addItem.setUpdateTime(new Date());
            addItems.add(addItem);
        });
        userTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addItems);
        dealTag(acitivityTagDto.getShId(), acitivityTagDto.getSignUserIds());
    }

    private void dealTag(Integer shId, List<Long> signUserIds) {
        //冗余排序最靠前的tag
        List<XhySignUserTag> newUserTags = getSignUserTagBySignUserIds(shId, signUserIds);
        Map<Long, List<Long>> userTagMap = newUserTags.stream().collect(Collectors.groupingBy(XhySignUserTag::getSignUserId, Collectors.mapping(XhySignUserTag::getTagId, Collectors.toList())));
        signUserIds.forEach(e -> {
            if (userTagMap.containsKey(e)) {
                Long minTagId = getMinTagId(userTagMap.get(e));
                XhySignUpUser signUpUser = new XhySignUpUser();
                signUpUser.setId(e);
                signUpUser.setTagId(minTagId);
                signUpUserWriteSupport.updateById(signUpUser);
            } else {
                signUpUserWriteSupport.clearTagId(shId, e);
            }
        });
    }

    @Override
    public void batchDeleteTags(AcitivityTagDto acitivityTagDto) {
        requireAvailableTag(acitivityTagDto.getTagId(), acitivityTagDto.getShId());
        requireSignUpUsers(acitivityTagDto.getSignUserIds(), acitivityTagDto.getShId());
        List<XhySignUserTag> userTags = getBySignUserIdsAndTag(acitivityTagDto.getShId(), acitivityTagDto.getSignUserIds(), acitivityTagDto.getTagId());
        if (CommonUtil.collectionIsNotNull(userTags)) {
            List<XhySignUserTag> updateItems = new ArrayList<>();
            for (XhySignUserTag item : userTags) {
                XhySignUserTag updateItem = new XhySignUserTag();
                updateItem.setId(item.getId());
                updateItem.setDeleted(true);
                updateItem.setUpdateTime(new Date());
                updateItems.add(updateItem);
            }
            userTagMapper.batchUpdateSelective(updateItems);
            List<Long> signUserIds = userTags.stream().map(XhySignUserTag::getSignUserId).collect(Collectors.toList());
            dealTag(acitivityTagDto.getShId(), signUserIds);
        }
    }
}
