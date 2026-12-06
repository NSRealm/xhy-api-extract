package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.SubjectTagDto;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyTagGroupMapper;
import com.shy.db.dao.XhyTagMapper;
import com.shy.db.dao.XhyTagSubjectMapper;
import com.shy.db.entity.XhyTag;
import com.shy.db.entity.XhyTagGroup;
import com.shy.db.entity.XhyTagSubject;
import com.shy.db.service.TagService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 标签api
 * @createTime 2024年05月24日 10:57:00
 */
@Service
public class TagServiceImpl implements TagService, SortDragEnable {

    @Autowired
    private XhyTagMapper tagMapper;
    @Autowired
    private XhyTagGroupMapper groupMapper;
    @Autowired
    private XhyTagSubjectMapper subjectMapper;

    @Override
    public Map<String, Object> groupList(Integer shId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhyTagGroup> tagGroups = getGroups(shId);

        setGroupTags(tagGroups);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", tagGroups);
        map.put("total", ((int) PageInfo.of(tagGroups).getTotal()));

        return map;
    }

    private List<XhyTagGroup> getGroups(Integer shId) {
        ZPExample example = new ZPExample(XhyTagGroup.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return groupMapper.selectByExample(example);
    }

    @Override
    public List<XhyTag> getTagsByShId(Integer shId) {
        ZPExample example = new ZPExample(XhyTag.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return tagMapper.selectByExample(example);
    }

    private void setGroupTags(List<XhyTagGroup> tagGroups) {
        if (tagGroups.isEmpty()) {
            return;
        }
        List<Long> groupIds = tagGroups.stream().map(XhyTagGroup::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyTag.class);
        example.or().andIn("groupId", groupIds).andEqualTo("deleted", 0);
        List<XhyTag> tags = tagMapper.selectByExample(example);
        Map<Long, List<XhyTag>> groupMap = tags.stream().collect(Collectors.groupingBy(XhyTag::getGroupId));
        tagGroups.forEach(e -> e.setTags(groupMap.get(e.getId())));
    }

    @Override
    public void addGroup(XhyTagGroup record) {
        checkGroupName(record);
        record.setSortOrder(getGroupMaxSort(record.getShId()) + 1);
        record.setCreateTime(new Date());
        record.setUpdateTime(new Date());
        groupMapper.insertSelective(record);
    }

    private Integer getGroupMaxSort(Integer shId) {
        return groupMapper.getMaxSort(shId);
    }

    private void checkGroupName(XhyTagGroup record) {
        ZPExample example = new ZPExample(XhyTagGroup.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", record.getShId())
                .andEqualTo("groupName",record.getGroupName())
                .andEqualTo("deleted", 0);

        if (record.getId() != null) {
            criteria.andNotEqualTo("id", record.getId());
        }
        XhyTagGroup exist = groupMapper.selectByExampleLimitOne(example);
        AssertUtils.error(exist != null, "已存在同名分组名称！");
    }

    @Override
    public void updateGroup(XhyTagGroup record) {
        if (record.getShId() != null) {
            requireGroup(record.getId(), record.getShId());
        }
        checkGroupName(record);
        record.setUpdateTime(new Date());
        groupMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroup(Integer groupId) {
        deleteGroup(groupId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroup(Integer groupId, Integer shId) {
        requireGroup(groupId.longValue(), shId);
        groupMapper.logicDeleteById(groupId);
        List<Integer> tagIds = getTagIdsByGroupId(groupId, shId);
        if (tagIds.isEmpty()) {
            return;
        }
        deleteTagByIds(tagIds, shId);
        deleteSubjectTagByTagIds(tagIds, shId);
    }

    private void deleteSubjectTagByTagIds(List<Integer> tagIds, Integer shId) {
        ZPExample example = new ZPExample(XhyTagSubject.class);
        example.or().andIn("tagId", tagIds).andEqualTo("deleted", 0);
        if (shId != null) {
            example.and().andEqualTo("shId", shId);
        }
        XhyTagSubject tagSubject = new XhyTagSubject();
        tagSubject.setDeleted(true);
        tagSubject.setUpdateTime(new Date());
        subjectMapper.updateByExampleSelective(tagSubject, example);
    }

    private void deleteTagByIds(List<Integer> tagIds, Integer shId) {
        ZPExample example = new ZPExample(XhyTag.class);
        example.or().andIn("id", tagIds).andEqualTo("deleted", 0);
        if (shId != null) {
            example.and().andEqualTo("shId", shId);
        }
        XhyTag tag = new XhyTag();
        tag.setDeleted(true);
        tagMapper.updateByExampleSelective(tag, example);
    }

    private List<Integer> getTagIdsByGroupId(Integer groupId, Integer shId) {
        ZPExample example = new ZPExample(XhyTag.class);
        example.or().andEqualTo("groupId", groupId).andEqualTo("deleted", 0);
        if (shId != null) {
            example.and().andEqualTo("shId", shId);
        }
        return tagMapper.selectByExample(example).stream().map(XhyTag::getId).collect(Collectors.toList());
    }

    @Override
    public void moveGroup(Integer shId, Integer groupId, Integer sortOrder) {
        List<XhyTagGroup> groups = getGroups(shId);
        arrangeSort(groups, sortOrder, groupId.longValue());
        groupMapper.batchUpdateSelective(groups);
    }

    @Override
    public void addTag(XhyTag tag) {
        checkTagName(tag);
        tag.setCreateTime(new Date());
        tag.setUpdateTime(new Date());
        tagMapper.insertSelective(tag);
    }

    @Override
    public void updateTag(XhyTag tag) {
        if (tag.getShId() != null) {
            requireTag(tag.getId(), tag.getShId());
        }
        checkTagName(tag);
        tag.setUpdateTime(new Date());
        tagMapper.updateByPrimaryKeySelective(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(Integer tagId) {
        deleteTag(tagId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(Integer tagId, Integer shId) {
        requireTag(tagId, shId);
        tagMapper.logicDeleteById(tagId);
        ZPExample example = new ZPExample(XhyTagSubject.class);
        example.or().andEqualTo("tagId", tagId);
        if (shId != null) {
            example.and().andEqualTo("shId", shId);
        }
        XhyTagSubject tagSubject = new XhyTagSubject();
        tagSubject.setDeleted(true);
        tagSubject.setUpdateTime(new Date());
        subjectMapper.updateByExampleSelective(tagSubject, example);
    }

    @Override
    public void processSubjectTag(Integer shId, Long subjectId, Integer subjectType, List<Integer> tagIds) {
        if (tagIds == null) {
            return;
        }
        List<Integer> oldIds = getTagIdsBySubjectId(subjectId, subjectType);
        List<XhyTagSubject> adds = tagIds.stream()
                .filter(e -> !oldIds.contains(e))
                .distinct()
                .map(e -> {
                    XhyTagSubject tagSubject = new XhyTagSubject();
                    tagSubject.setShId(shId);
                    tagSubject.setId(SequenceUtils.getLongSequence());
                    tagSubject.setSubjectId(subjectId);
                    tagSubject.setSubjectType(subjectType);
                    tagSubject.setTagId(e);
                    return tagSubject;
                }).collect(Collectors.toList());
        if (!adds.isEmpty()) {
            subjectMapper.batchInsertSelectiveWithoutGeneratedKeys(adds);
        }
        List<Integer> deleteIds = oldIds.stream().filter(e -> !tagIds.contains(e)).collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            deleteBySubjectIdAndTagIds(deleteIds, subjectId, subjectType);
        }
    }

    private void deleteBySubjectIdAndTagIds(List<Integer> deleteIds, Long subjectId, Integer subjectType) {
        ZPExample example = new ZPExample(XhyTagSubject.class);
        XhyTagSubject tagSubject = new XhyTagSubject();
        tagSubject.setDeleted(true);
        example.or().andIn("tagId", deleteIds).andEqualTo("subjectId", subjectId)
                .andEqualTo("subjectType", subjectType);
        subjectMapper.updateByExampleSelective(tagSubject, example);
    }

    @Override
    public List<Integer> getTagIdsBySubjectId(Long subjectId, Integer subjectType) {
        List<XhyTagSubject> tagSubjects = getTagSubjects(subjectId, subjectType);
        return tagSubjects.stream().map(XhyTagSubject::getTagId).collect(Collectors.toList());
    }

    private List<XhyTagSubject> getTagSubjects(Long subjectId, Integer subjectType) {
        return getTagSubjects(subjectId, subjectType, null);
    }

    private List<XhyTagSubject> getTagSubjects(Long subjectId, Integer subjectType, Integer shId) {
        ZPExample example = new ZPExample(XhyTagSubject.class);
        example.or().andEqualTo("subjectId", subjectId)
                .andEqualTo("subjectType", subjectType)
                .andEqualTo("deleted", 0);
        if (shId != null) {
            example.and().andEqualTo("shId", shId);
        }
        return subjectMapper.selectByExample(example);
    }

    @Override
    public Map<Long, List<Integer>> getTagIdsBySubjectIds(Integer shId, List<Long> subjectIds, Integer subjectType) {
        if (subjectIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyTagSubject.class);
        example.or().andIn("subjectId", subjectIds).andEqualTo("shId", shId)
                .andEqualTo("subjectType", subjectType)
                .andEqualTo("deleted", 0);
        return subjectMapper.selectByExample(example).stream().collect(Collectors.groupingBy(XhyTagSubject::getSubjectId,
                Collectors.mapping(XhyTagSubject::getTagId, Collectors.toList())));
    }

    @Override
    public List<XhyTagSubject> getBySubjectIds(Integer shId, List<Long> subjectIds, Integer subjectType){
        if (shId==null || subjectIds.isEmpty() || subjectType==null) {
            return new ArrayList<>(0);
        }
        return subjectMapper.getBySubjectIds(shId, subjectIds, subjectType);
    }

    @Override
    public void batchInsert(List<XhyTagSubject> tags) {
        if (CollUtil.isEmpty(tags)) {
            return;
        }
        subjectMapper.batchInsertSelectiveWithoutGeneratedKeys(tags);
    }

    @Override
    public List<Long> getSubjectIdsByTagIds(Integer shId, List<Integer> tagIds, Integer subjectType) {
        ZPExample example = new ZPExample(XhyTagSubject.class);
        example.or().andIn("tagId", tagIds).andEqualTo("shId", shId)
                .andEqualTo("subjectType", subjectType)
                .andEqualTo("deleted", 0);
        return subjectMapper.selectByExample(example).stream().map(XhyTagSubject::getSubjectId).collect(Collectors.toList());
    }

    @Override
    public List<XhyTag> getTagByIds(List<Integer> tagIds) {
        return getTagByIds(tagIds, null);
    }

    private List<XhyTag> getTagByIds(List<Integer> tagIds, Integer shId) {
        if (tagIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyTag.class);
        example.or().andEqualTo("deleted", 0)
                .andIn("id", tagIds);
        if (shId != null) {
            example.and().andEqualTo("shId", shId);
        }
        return tagMapper.selectByExample(example);
    }

    @Override
    public List<XhyTagSubject> getTagInfos(Long subjectId, Integer subjectType) {
        return getTagInfos(subjectId, subjectType, null);
    }

    @Override
    public List<XhyTagSubject> getTagInfos(Long subjectId, Integer subjectType, Integer shId) {
        List<XhyTagSubject> tagSubjects = getTagSubjects(subjectId, subjectType, shId);
        List<Integer> tagIds = tagSubjects.stream().map(XhyTagSubject::getTagId).collect(Collectors.toList());
        List<XhyTag> tagList = getTagByIds(tagIds, shId);
        Map<Integer, String> tagMap = tagList.stream().collect(Collectors.toMap(XhyTag::getId, XhyTag::getTagName));
        tagSubjects.forEach(e -> e.setTagName(tagMap.get(e.getTagId())));

        return tagSubjects;
    }

    @Override
    public void addSubjectTag(XhyTagSubject tagSubject) {
        if (tagSubject.getShId() != null) {
            requireTag(tagSubject.getTagId(), tagSubject.getShId());
        }
        List<Integer> tagIds = getTagIdsBySubjectId(tagSubject.getSubjectId(), tagSubject.getSubjectType());
        if (tagIds.contains(tagSubject.getTagId())) {
            throw new ValidateException("已有对应标签，请勿重复添加！");
        }
        tagSubject.setId(SequenceUtils.getLongSequence());
        tagSubject.setCreateTime(new Date());
        tagSubject.setUpdateTime(new Date());
        subjectMapper.insertSelective(tagSubject);
    }

    @Override
    public void deleteSubjectTag(Long tsId) {
        deleteSubjectTag(tsId, null);
    }

    @Override
    public void deleteSubjectTag(Long tsId, Integer shId) {
        requireSubjectTag(tsId, shId);
        subjectMapper.logicDeleteById(tsId);
    }

    @Override
    public void batchAddSubjectTags(SubjectTagDto subjectTagDto) {
        if (subjectTagDto.getShId() != null) {
            requireTag(subjectTagDto.getTagId(), subjectTagDto.getShId());
        }
        List<XhyTagSubject> tagSubjects = getByTagIdAndSubjectIds(subjectTagDto.getShId(), subjectTagDto.getSubjectIds(), subjectTagDto.getSubjectType(), subjectTagDto.getTagId());
        List<Long> existSubjectIds = tagSubjects.stream().map(XhyTagSubject::getSubjectId).collect(Collectors.toList());
        subjectTagDto.getSubjectIds().removeAll(existSubjectIds);
        List<XhyTagSubject> addItems = new ArrayList<>();
        subjectTagDto.getSubjectIds().forEach(e -> {
            XhyTagSubject addItem = new XhyTagSubject();
            addItem.setSubjectId(e);
            addItem.setTagId(subjectTagDto.getTagId());
            addItem.setShId(subjectTagDto.getShId());
            addItem.setSubjectType(subjectTagDto.getSubjectType());
            addItem.setId(SequenceUtils.getLongSequence());
            addItem.setCreateTime(new Date());
            addItem.setUpdateTime(new Date());
            addItems.add(addItem);
        });
        subjectMapper.batchInsertSelectiveWithoutGeneratedKeys(addItems);
    }

    @Override
    public void batchDeleteSubjectTags(SubjectTagDto subjectTagDto) {
        if (subjectTagDto.getShId() != null) {
            requireTag(subjectTagDto.getTagId(), subjectTagDto.getShId());
        }
        List<XhyTagSubject> tagSubjects = getByTagIdAndSubjectIds(subjectTagDto.getShId(), subjectTagDto.getSubjectIds(), subjectTagDto.getSubjectType(), subjectTagDto.getTagId());
        if (CommonUtil.collectionIsNotNull(tagSubjects)) {
            List<XhyTagSubject> updateItems = new ArrayList<>();
            for (XhyTagSubject item : tagSubjects) {
                XhyTagSubject updateItem = new XhyTagSubject();
                updateItem.setId(item.getId());
                updateItem.setDeleted(true);
                updateItem.setUpdateTime(new Date());
                updateItems.add(updateItem);
            }
            subjectMapper.batchUpdateSelective(updateItems);
        }
    }

    /**
     * 查询所有subjectId都有的tagId
     */
    @Override
    public List<Integer> batchGetSubjectTags(Integer shId, List<Long> subjectIds, Integer subjectType) {
        ZPExample example = new ZPExample(XhyTagSubject.class);
        example.or().andIn("subjectId", subjectIds).andEqualTo("shId", shId)
                .andEqualTo("subjectType", subjectType)
                .andEqualTo("deleted", 0);
        List<XhyTagSubject> list = subjectMapper.selectByExample(example);
        Map<Integer, List<Long>> tagMap = list.stream().collect(Collectors.groupingBy(XhyTagSubject::getTagId,
                Collectors.mapping(XhyTagSubject::getSubjectId, Collectors.toList())));
        return tagMap.keySet().stream().filter(e -> tagMap.get(e).stream().distinct().count() == subjectIds.size()).collect(Collectors.toList());
    }

    private List<XhyTagSubject> getByTagIdAndSubjectIds(Integer shId, List<Long> subjectIds, Integer subjectType, Integer tagId) {
        ZPExample example = new ZPExample(XhyTagSubject.class);
        example.and().andEqualTo("shId", shId).andEqualTo("subjectType", subjectType)
                .andEqualTo("tagId", tagId).andIn("subjectId", subjectIds).andEqualTo("deleted", false);
        return subjectMapper.selectByExample(example);
    }

    /** 管理端按 id + 登录租户查回标签组；内部无租户调用保留主键查询。 */
    private XhyTagGroup requireGroup(Long groupId, Integer shId) {
        XhyTagGroup group = shId == null
                ? groupMapper.selectByPrimaryKey(groupId)
                : groupMapper.selectByPrimaryKeyWithTenant(groupId, shId);
        if (group == null || Boolean.TRUE.equals(group.getDeleted())) {
            throw new ValidateException("未找到标签分组！");
        }
        return group;
    }

    /** 管理端按 id + 登录租户查回标签；内部无租户调用保留主键查询。 */
    private XhyTag requireTag(Integer tagId, Integer shId) {
        XhyTag tag = shId == null
                ? tagMapper.selectByPrimaryKey(tagId)
                : tagMapper.selectByPrimaryKeyWithTenant(tagId, shId);
        if (tag == null || Boolean.TRUE.equals(tag.getDeleted())) {
            throw new ValidateException("未找到标签！");
        }
        return tag;
    }

    /** 管理端按 id + 登录租户查回主体标签记录。 */
    private XhyTagSubject requireSubjectTag(Long tsId, Integer shId) {
        XhyTagSubject tagSubject = shId == null
                ? subjectMapper.selectByPrimaryKey(tsId)
                : subjectMapper.selectByPrimaryKeyWithTenant(tsId, shId);
        if (tagSubject == null || Boolean.TRUE.equals(tagSubject.getDeleted())) {
            throw new ValidateException("未找到主体标签！");
        }
        return tagSubject;
    }

    private void checkTagName(XhyTag tag) {
        ZPExample example = new ZPExample(XhyTag.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", tag.getShId())
                .andEqualTo("tagName", tag.getTagName())
                .andEqualTo("deleted", 0);
        if (tag.getId() != null) {
            criteria.andNotEqualTo("id", tag.getId());
        }
        XhyTag exist = tagMapper.selectByExampleLimitOne(example);
        AssertUtils.error(exist != null, "标签名称已存在！");
    }

    @Override
    public List<XhyTagGroup> listMemberTagTreeForWx(Integer shId) {
        List<XhyTagGroup> tagGroups = getGroups(shId);
        setGroupTags(tagGroups);
        return tagGroups;
    }

    @Override
    public List<XhyTag> listTagsByGroupId(Integer shId, Long groupId) {
        if (shId == null || groupId == null) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyTag.class);
        example.or().andEqualTo("shId", shId).andEqualTo("groupId", groupId).andEqualTo("deleted", 0);
        example.setOrderByClause("id");
        return tagMapper.selectByExample(example);
    }

}
