package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.event.TagDeleteEvent;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.client.ResourceClient;
import com.shy.db.dao.ZpPeriodicalMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpPeriodical;
import com.shy.db.entity.ZpRole;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.service.*;
import com.shy.db.spi.member.ResourcePermissionSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PeriodicalServiceImpl implements PeriodicalService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PeriodicalServiceImpl.class);
    @Resource
    private ZpPeriodicalMapper periodicalMapper;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private ResourceClient resourceClient;
    @Autowired
    private RoleService roleService;
    @Autowired
    private ResourcePermissionSpi resourcePermissionSpi;
    @Autowired
    private ArticleInteractiveService articleInteractiveService;

    @Override
    public Map<String, Object> getWxPeriodicalList(Integer shId, Integer page, Integer size, Long userId, Integer tagId, String keyword) {
        List<ZpPeriodical> list = getPeriodicalList(shId, page, size, tagId, keyword);
        if (null == list || list.isEmpty()) {
            return null;
        }
        setTagName(shId, list);
        setPermission(shId, list);
        list.forEach(e -> {
            e.setResourcePath(null);
            e.setPdfImg(null);
        });
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        return map;
    }

    private List<ZpPeriodical> getPeriodicalList(Integer shId, Integer page, Integer size, Integer tagId, String keyword) {
        ZPExample example = new ZPExample(ZpPeriodical.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("publishStatus", 1).andLessThanOrEqualTo("publishTime", new Date());
        if (tagId != null) {
            criteria.andEqualTo("tagId", tagId);
        }
        if (StringUtils.isNotBlank(keyword)) {
            criteria.andLike("title", "%" + keyword + "%");
        }
        // 如果是官网就过滤掉需要会员身份以上才能看的电子会刊
        example.selectProperties("id", "title", "thumbImg", "resourcePath", "publishTime", "pdfImg", "roleCode", "tagId", "publishStatus");
        example.setOrderByClause("is_top desc,publish_time desc,id desc");
        List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.PERIODICAL.getType(), null);
        List<Integer> tagIdList = tagList.stream().map(XhyClassification::getId).collect(Collectors.toList());
        if (tagId != null && !tagIdList.contains(tagId)) {
            throw new ValidateException("该分类不存在");
        }
        PageHelper.startPage(page, size);
        return periodicalMapper.selectByExample(example);
    }

    private void setPermission(Integer shId, List<ZpPeriodical> list) {
        Map<Integer, String> roleMap = roleService.getList(shId).stream().filter(e -> e.getRoleCode() < 4).collect(Collectors.toMap(ZpRole::getRoleCode, ZpRole::getRoleName));
        list.forEach(e -> {
            e.setPermission(roleMap.getOrDefault(e.getRoleCode(), RoleLevelEnum.VISITOR.getDesc()));
        });
    }

    @Override
    public ZpPeriodical getPeriodicalDetailById(Integer shId, Long id, Long userId) {
        ZpPeriodical periodical = shId == null ? periodicalMapper.selectByPrimaryKey(id) : periodicalMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (userId != null && userId == -1 || periodical == null) {
            return periodical;
        }
        Integer roleCode = resourcePermissionSpi.getUserRoleCode(shId, userId, EmployeeResourceEnum.PERIODICAL_ACCESS.getResourceId());
        if (roleCode > periodical.getRoleCode()) {
            throw new NoAuthorityException();
        }
        articleInteractiveService.addOrUpdateInteractive(shId, id, userId, 11);
        return periodical;
    }

    @Override
    public Integer addRecord(ZpPeriodical record) {
        record.setId(SequenceUtils.getLongSequence());
        return periodicalMapper.insertSelective(record);
    }

    @Override
    public Integer updateRecord(ZpPeriodical record) {
        return periodicalMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public Integer updateRecord(ZpPeriodical record, Integer shId) {
        if (shId == null) {
            return updateRecord(record);
        }
        requirePeriodical(record.getId(), shId);
        record.setShId(shId);
        return updateRecord(record);
    }

    @Override
    public Map<String, Object> getAdminPeriodicalList(Integer shId, Boolean publishStatus, Integer page, Integer size, Integer tagId, String title) {
        Map<String, Object> map = new HashMap<>();
        map.put("hasUnKnownTag", false);
        List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.PERIODICAL.getType(), null);
        List<Integer> tagIdList = tagList.stream().map(XhyClassification::getId).collect(Collectors.toList());
        //当查询的tagId不存在时，将tagId置为空，默认查询全部，并添加标识给前端。
        if (!tagIdList.contains(tagId) && tagId != null) {
            tagId = null;
            map.put("hasUnKnownTag", true);
        }
        ZPExample example = new ZPExample(ZpPeriodical.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (publishStatus != null) {
            criteria.andEqualTo("publishStatus", publishStatus ? 1 : 0);
        }
        if (tagId != null) {
            criteria.andEqualTo("tagId", tagId);
        }
        if (CommonUtil.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        example.selectProperties("id", "title", "thumbImg", "resourcePath", "publishTime", "publishStatus", "tagId", "roleCode", "pdfImg");
        example.setOrderByClause("is_top desc,publish_time desc,id desc");
        PageHelper.startPage(page, size);
        List<ZpPeriodical> list = periodicalMapper.selectByExample(example);
        if (null == list || list.isEmpty()) {
            return null;
        }
        setPermission(shId, list);
        setTagName(shId, list);
        setViews(shId, list);
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        return map;
    }

    private void setViews(Integer shId, List<ZpPeriodical> list) {
        List<Long> ids = list.stream().map(ZpPeriodical::getId).collect(Collectors.toList());
        Map<Long, ArticleInteractiveData> dataMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 11, ids);
        list.forEach(e -> {
            e.setViewCount(dataMap.getOrDefault(e.getId(), new ArticleInteractiveData()).getViews());
        });
    }

    private void setTagName(Integer shId, List<ZpPeriodical> list) {
        List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.PERIODICAL.getType(), null);
        Map<Integer, String> tagMap = tagList.stream().filter(e -> e.getTagName() != null).collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
        list.forEach(e -> {
            if (e.getTagId() != null) {
                e.setTagName(tagMap.get(e.getTagId()));
            }
        });
    }

    @Override
    public Integer deleteRecord(Long id) {
        ZpPeriodical record = new ZpPeriodical();
        record.setId(id);
        record.setDeleted(1);
        return periodicalMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public Integer deleteRecord(Long id, Integer shId) {
        if (shId == null) {
            return deleteRecord(id);
        }
        requirePeriodical(id, shId);
        return deleteRecord(id);
    }

    @EventListener(TagDeleteEvent.class)
    public void cleanTag(TagDeleteEvent event) {
        if (!event.getType().equals(ClassificationTypeEnum.PERIODICAL.getType())) {
            return;
        }
        ZPExample example = new ZPExample(ZpPeriodical.class);
        example.or().andEqualTo("shId", event.getShId()).andEqualTo("tagId", event.getTagId()).andEqualTo("deleted", 0);
        List<ZpPeriodical> periodicals = periodicalMapper.selectByExample(example);
        if (!periodicals.isEmpty()) {
            periodicals.forEach(e -> e.setTagId(null));
            periodicalMapper.batchUpdate(periodicals);
        }
    }

    @Override
    public List<XhyClassification> getPeriodicalTypeList(Integer shId) {
        ZPExample example = new ZPExample(ZpPeriodical.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("publishStatus", 1).andLessThanOrEqualTo("publishTime", new Date());
        List<ZpPeriodical> list = periodicalMapper.selectByExample(example);
        List<XhyClassification> tagList = classificationService.getListByType(shId, ClassificationTypeEnum.PERIODICAL.getType(), null);
        List<Integer> tagIdList = list.stream().map(ZpPeriodical::getTagId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        tagList = tagList.stream().filter(e -> tagIdList.contains(e.getId())).collect(Collectors.toList());
        return tagList;
    }

    @Override
    public void toImg(Integer shId, Long id) {
        ZpPeriodical periodical = shId == null ? periodicalMapper.selectByPrimaryKey(id) : periodicalMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (periodical == null || !Objects.equals(periodical.getShId(), shId)) {
            return;
        }
        resourceClient.pdf2Images(shId, periodical.getResourcePath(), periodical.getTitle(), id);
    }

    /**
     * 管理端会刊操作统一按 id + sh_id 校验归属。
     */
    private void requirePeriodical(Long id, Integer shId) {
        ZpPeriodical periodical = periodicalMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (periodical == null || Objects.equals(periodical.getDeleted(), 1)) {
            throw new ValidateException("会刊不存在！");
        }
    }

    @Override
    public List<ZpPeriodical> findByTagId(Integer shId, Integer tagId, Integer limit) {
        ZPExample example = new ZPExample(ZpPeriodical.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("publishStatus", 1).andLessThanOrEqualTo("publishTime", new Date()).andEqualTo("tagId", tagId);
        example.selectProperties("id", "title", "thumbImg", "resourcePath", "publishTime", "pdfImg", "publishStatus");
        example.setOrderByClause("is_top desc,publish_time desc,id desc limit " + limit);
        return periodicalMapper.selectByExample(example);
    }
}
