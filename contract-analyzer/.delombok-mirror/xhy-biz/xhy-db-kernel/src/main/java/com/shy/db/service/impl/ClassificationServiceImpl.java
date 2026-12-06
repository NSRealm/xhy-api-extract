package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.Constants;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.vo.DataSourceVo;
import com.shy.db.dao.XhyClassificationMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.common.event.TagDeleteEvent;
import com.shy.db.service.ClassificationService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.TagNumVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import tk.mybatis.mapper.util.Sqls;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClassificationServiceImpl implements ClassificationService, SortDragEnable {
    @Resource
    private XhyClassificationMapper classificationMapper;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public List<XhyClassification> getListByType(Integer shId, Integer type, Boolean isShow) {
        return getListByType(shId, type, null, isShow, null, null);
    }

    @Override
    public List<XhyClassification> getListByType(Integer shId, Integer type, Integer parentId, Boolean isShow, String sortField, String sortType) {
        ZPExample example = new ZPExample(XhyClassification.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("type", type)
                .andEqualTo("deleted", 0);
        if (isShow != null && isShow) {
            criteria.andEqualTo("isShow", 1);
        }
        if (parentId != null) {
            criteria.andEqualTo("parentId", parentId);
        }
        if(CommonUtil.isBlank(sortField) || CommonUtil.isBlank(sortType)){
            example.setOrderByClause("sort_order asc, id ");
        }else{
            example.setOrderByClause(sortField + " " + sortType);
        }
        return classificationMapper.selectByExample(example);
    }

    @Override
    public void addOne(XhyClassification classification) {
        // parentId 未传统一兜底为 0（一级），保证新旧调用方都能正常工作
        if (classification.getParentId() == null) {
            classification.setParentId(0);
        }
        checkName(classification);

        // 排序号按同 sh_id + type 全局递增，一级与二级共用一套排序值（保持原历史行为）
        classification.setSortOrder(getMaxSort(classification.getShId(), classification.getType()) + 1);
        classification.setCreateTime(new Date());
        classification.setUpdateTime(new Date());
        classificationMapper.insertSelective(classification);

        //删除redis导航栏缓存
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + classification.getShId() + ":");
    }

    /**
     * 同 sh_id + type 下最大排序号（一级与二级共用一套排序值）
     */
    private Integer getMaxSort(Integer shId, Integer type) {
        return classificationMapper.getMaxSort(shId, type);
    }

    @Override
    public void updateOne(XhyClassification classification) {
        checkName(classification);

        classification.setUpdateTime(new Date());
        classificationMapper.updateByPrimaryKeySelective(classification);

        //删除redis导航栏缓存
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + classification.getShId() + ":");
    }

    @Override
    public void updateOne(XhyClassification classification, Integer shId) {
        // 管理端只允许修改本租户分类，先按 id + sh_id 校验再复用原逻辑
        requireClassification(classification.getId(), shId);
        classification.setShId(shId);
        updateOne(classification);
    }

    /**
     * 校验分类属于当前租户且未删除
     */
    private XhyClassification requireClassification(Integer id, Integer shId) {
        XhyClassification classification = classificationMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(classification == null || Objects.equals(classification.getDeleted(), 1), "未找到分类！");
        return classification;
    }

    /**
     * 名称唯一性校验：同 sh_id + type + parent_id 维度下 tagName 唯一。
     * 兼容旧调用方：未传 parentId 时（编辑场景以原记录 parent_id 作为对照），
     * 当 type 还未启用二级、全部数据 parent_id=0 时等价于原"同 type 全局唯一"。
     */
    private void checkName(XhyClassification classification) {
        Integer parentId = resolveParentIdForCheck(classification);

        ZPExample example = new ZPExample(XhyClassification.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", classification.getShId())
                .andEqualTo("type", classification.getType())
                .andEqualTo("parentId", parentId)
                .andEqualTo("deleted", 0)
                .andEqualTo("tagName", classification.getTagName());
        if (classification.getId() != null) {
            criteria.andNotEqualTo("id", classification.getId());
        }
        XhyClassification exist = classificationMapper.selectByExampleLimitOne(example);
        AssertUtils.error(exist != null, "分类名称已存在！");
    }

    /**
     * 解析参与名称唯一性校验的 parentId：
     * - 新增/入参带 parentId 时以入参为准
     * - 编辑且入参未带 parentId 时回查原记录的 parentId（避免漏掉同级重名）
     */
    private Integer resolveParentIdForCheck(XhyClassification classification) {
        if (classification.getParentId() != null) {
            return classification.getParentId();
        }
        if (classification.getId() != null) {
            XhyClassification old = classificationMapper.selectByPrimaryKey(classification.getId());
            if (old != null && old.getParentId() != null) {
                return old.getParentId();
            }
        }
        return 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logicDeleteOne(Integer tagId) {
        XhyClassification classification = classificationMapper.selectByPrimaryKey(tagId);
        if (classification == null) {
            return;
        }
        Integer type = classification.getType();
        Integer shId = classification.getShId();
        Integer parentId = classification.getParentId() == null ? 0 : classification.getParentId();

        // 一级分类删除时先级联逻辑删二级（每个二级也走完整删除路径，触发各自 TagDeleteEvent，
        // 监听方（培训/专家/活动等）的 cleanTag 才能清理使用该二级分类的业务数据）
        // 注意：级联放在前面，避免先重排自身 sort_order 后，子分类基于的旧序号被错位
        if (parentId == 0) {
            List<XhyClassification> children = getListByType(shId, type, tagId, null, null, null);
            for (XhyClassification child : children) {
                logicDeleteOne(child.getId());
            }
            // 子分类删除时 sort_order 大于本节点的会逐个 -1，这里需要按当前最新值重排自身后继
            classification = classificationMapper.selectByPrimaryKey(tagId);
        }

        // 同 sh_id + type 下 sort_order 大于自身的统一 -1（一级与二级共用一套排序值）
        classificationMapper.updateDeleteSort(shId, type, classification.getSortOrder());

        //发布标签删除事件，清空对应主体的标签
        applicationContext.publishEvent(new TagDeleteEvent(shId, tagId, type));

        classificationMapper.logicDeleteById(tagId);
        //删除redis导航栏缓存（实际 key 带 siteId，按前缀批量删除）
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logicDeleteOne(Integer tagId, Integer shId) {
        // 管理端删除前先确认分类归属，防止仅凭 id 删除其他租户分类
        requireClassification(tagId, shId);
        logicDeleteOne(tagId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveUpOrDown(Integer tagId, Integer sortOrder) {
        XhyClassification record = classificationMapper.selectByPrimaryKey(tagId);
        AssertUtils.error(record == null, "未找到分类！");
        // 排序覆盖同 sh_id + type 下全部分类（一级与二级共用一套排序值，保持原历史行为）
        List<XhyClassification> classificationList = getListByType(record.getShId(), record.getType(), null);
        arrangeSort(classificationList, sortOrder, tagId);
        classificationMapper.batchUpdateSelective(classificationList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveUpOrDown(Integer tagId, Integer sortOrder, Integer shId) {
        // 管理端排序前先校验分类归属
        requireClassification(tagId, shId);
        moveUpOrDown(tagId, sortOrder);
    }

    @Override
    public Map<String, Object> getListWithTotal(Integer shId, int type, Integer page, Integer size) {
        return getListWithTotal(shId, type, null, page, size, null, null);
    }

    @Override
    public Map<String, Object> getListWithTotal(Integer shId, int type, Integer parentId, Integer page, Integer size, String sortField, String sortType) {
        //size == 0 查询全部，不分页
        if (size > 0) {
            PageHelper.startPage(page, size);
        }
        List<XhyClassification> classifications = getListByType(shId, type, parentId, null, sortField, sortType);

        // 拉一级列表时填充 childNum，便于前端展示"是否有子分类"
        fillChildNum(shId, parentId, classifications);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", classifications);
        if (size > 0) {
            map.put("total", ((int) PageInfo.of(classifications).getTotal()));
        }

        return map;
    }

    /**
     * 当查询的是一级分类（parentId=0）且结果非空时，批量回填每条记录的 childNum。
     * 仅启用了二级分类的 type 会真正有 childNum > 0，其它 type 字段为 0，不影响前端。
     */
    private void fillChildNum(Integer shId, Integer parentId, List<XhyClassification> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        // parentId 为 null（不过滤）或 0（一级）时需要回填
        if (parentId != null && parentId != 0) {
            return;
        }
        List<Integer> ids = list.stream()
                .filter(e -> e.getParentId() != null && e.getParentId() == 0)
                .map(XhyClassification::getId)
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return;
        }
        List<TagNumVo> tagNumVos = classificationMapper.getChildNum(shId, ids);
        Map<Integer, Integer> childMap = CollUtil.isEmpty(tagNumVos)
                ? new HashMap<>(0)
                : tagNumVos.stream().collect(Collectors.toMap(TagNumVo::getParentId, TagNumVo::getChildNum));
        list.forEach(e -> {
            if (e.getParentId() != null && e.getParentId() == 0) {
                e.setChildNum(childMap.getOrDefault(e.getId(), 0));
            }
        });
    }

    @Override
    public List<XhyClassification> getTagTree(Integer shId, Integer type) {
        // 拉全量同 sh_id + type 数据后按 parent_id 拼装：一级挂载在结果列表，二级挂到对应一级的 childTags
        List<XhyClassification> all = getListByType(shId, type, null, null, null, null);
        if (CollUtil.isEmpty(all)) {
            return new ArrayList<>(0);
        }
        List<XhyClassification> parents = all.stream()
                .filter(e -> e.getParentId() != null && e.getParentId() == 0)
                .collect(Collectors.toList());
        List<XhyClassification> children = all.stream()
                .filter(e -> e.getParentId() != null && e.getParentId() > 0)
                .collect(Collectors.toList());
        if (!children.isEmpty()) {
            Map<Integer, XhyClassification> parentMap = parents.stream()
                    .collect(Collectors.toMap(XhyClassification::getId, e -> e));
            children.forEach(c -> {
                XhyClassification parent = parentMap.get(c.getParentId());
                if (parent != null) {
                    parent.getChildTags().add(c);
                }
            });
        }
        return parents;
    }

    @Override
    public void batchUpdate(List<XhyClassification> tagList) {
        if (!tagList.isEmpty()) {
            classificationMapper.batchUpdateSelective(tagList);
        }
    }

    @Override
    public void batchUpdate(List<XhyClassification> tagList, Integer shId) {
        if (tagList == null || tagList.isEmpty()) {
            return;
        }
        // 批量更新前逐条校验归属，并统一覆盖为登录租户，避免一次请求写入多租户数据
        for (XhyClassification tag : tagList) {
            requireClassification(tag.getId(), shId);
            tag.setShId(shId);
        }
        batchUpdate(tagList);
    }

    @Override
    public Map<Integer, String> getTagNameByIds(Integer shId, List<Integer> ids) {
        if (ids.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyClassification.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0).andIn("id", ids);
        List<XhyClassification> tagList = classificationMapper.selectByExample(example);
        return tagList.stream().collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
    }

    @Override
    public void sortByWord(Integer shId, Integer type) {
        List<XhyClassification> tagList = getListByType(shId, type, null);
        if (tagList.isEmpty()) {
            return;
        }
        tagList = tagList.stream().sorted(XhyClassification::compare).collect(Collectors.toList());
        for (int i = 0; i < tagList.size(); i++) {
            tagList.get(i).setSortOrder(i + 1);
        }
        batchUpdate(tagList);
    }

    @Override
    public Map<String, Integer> getTagNameIdMap(Integer shId, Integer type) {
        Example example = Example.builder(XhyClassification.class)
                .select("id", "tagName").where(
                        Sqls.custom().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("deleted", 0)
                ).build();
        List<XhyClassification> classifications = classificationMapper.selectByExample(example);
        return classifications.stream().collect(Collectors.toMap(XhyClassification::getTagName, XhyClassification::getId));
    }

    @Override
    public LinkedHashMap<Integer, String> getTagIdNameMap(Integer shId, Integer type) {
        Example example = Example.builder(XhyClassification.class)
                .select("id", "tagName").where(
                        Sqls.custom().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("deleted", 0)
                ).orderByAsc("sortOrder").build();
        List<XhyClassification> classifications = classificationMapper.selectByExample(example);
        return classifications.stream().collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName, (a,b) -> a, LinkedHashMap::new));
    }

    @Override
    public List<XhyClassification> getTagByIds(List<? extends Number> usedTagId) {
        if (usedTagId.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyClassification.class);
        example.or().andEqualTo("deleted", 0).andIn("id", usedTagId);
        return classificationMapper.selectByExample(example);
    }

    @Override
    public void batchInsertTags(List<XhyClassification> classifications) {
        classificationMapper.batchInsertSelective(classifications);
    }

    @Override
    public List<XhyClassification> getByTypeAndName(Integer shId, Integer type, List<String> tagName) {
        if (tagName.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyClassification.class);
        example.or().andEqualTo("shId", shId).andIn("tagName", tagName)
                .andEqualTo("type", type).andEqualTo("deleted", 0);
        return classificationMapper.selectByExample(example);
    }

    @Override
    public XhyClassification createCommonOne(Integer shId, Integer type, String tagName, Boolean isShow, Integer sortOrder) {
        XhyClassification classification = new XhyClassification();
        classification.setTagName(tagName);
        classification.setType(type);
        classification.setCreateTime(new Date());
        classification.setUpdateTime(new Date());
        classification.setShId(shId);
        classification.setDeleted(0);
        classification.setSortOrder(sortOrder);
        classification.setIsShow(isShow);
        return classification;
    }

    @Override
    public void updateIsShowStatus(Integer id, Boolean isShow) {
        XhyClassification classification = new XhyClassification();
        classification.setId(id);
        classification.setIsShow(isShow);
        classificationMapper.updateByPrimaryKeySelective(classification);
    }

    @Override
    public void updateIsShowStatus(Integer id, Boolean isShow, Integer shId) {
        // 管理端切换显示状态前先校验分类归属
        requireClassification(id, shId);
        updateIsShowStatus(id, isShow);
    }

    @Override
    public Map<Integer, String> getIdTagNameMap(Integer shId, Integer type) {
        List<XhyClassification> classificationList = getListByType(shId, type, null);
        return classificationList.stream().collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
    }

    @Override
    public List<DataSourceVo> getClassificationDataSource(Integer shId, Integer type, Integer parentId) {
        ZPExample example = new ZPExample(XhyClassification.class);
        example.or().andEqualTo("shId", shId).andEqualTo("type", type)
                .andEqualTo("parentId", parentId).andEqualTo("deleted", 0);
        List<XhyClassification> list = classificationMapper.selectByExample(example);
        List<DataSourceVo> result = new ArrayList<>();
        if (CommonUtil.collectionIsNotNull(list)) {
            list.forEach(e -> {
                DataSourceVo dataSourceVo = new DataSourceVo();
                dataSourceVo.setId(e.getId().longValue());
                dataSourceVo.setName(e.getTagName());
                result.add(dataSourceVo);
            });
        }
        return result;
    }

    @Override
    public List<XhyClassification> getByIds(Integer shId, List<Integer> ids) {
        if (ids.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyClassification.class);
        example.or().andEqualTo("shId", shId).andIn("id", ids)
                .andEqualTo("deleted", 0);
        return classificationMapper.selectByExample(example);
    }

    @Override
    public XhyClassification getById(Integer classificationId) {
        return classificationMapper.selectByPrimaryKey(classificationId);
    }

    @Override
    public XhyClassification getById(Integer classificationId, Integer shId) {
        XhyClassification classification = classificationMapper.selectByPrimaryKeyWithTenant(classificationId, shId);
        // 已删除分类不返回，避免管理端继续编辑
        return classification != null && Objects.equals(classification.getDeleted(), 1) ? null : classification;
    }
}
