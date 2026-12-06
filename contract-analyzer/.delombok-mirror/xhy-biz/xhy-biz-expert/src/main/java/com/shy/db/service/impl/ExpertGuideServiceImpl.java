package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.Constants;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.common.vo.HomeModuleItem;
import com.shy.db.dao.ZpExpertGuideMapper;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.dto.ExpertTagInfo;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExpertGuide;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.ExpertQueryService;
import com.shy.db.service.ExpertGuideService;
import com.shy.db.service.ExpertTagService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ExpertGuideInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class ExpertGuideServiceImpl implements ExpertGuideService {

    @Autowired
    private ZpExpertGuideMapper expertGuideMapper;

    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private ExpertQueryService expertQueryService;
    @Autowired
    private ExpertTagService expertTagService;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public Map<String, Object> getGuideList(Integer shId, String keyword, Integer tagId, Boolean publishStatus,
                                            Integer page, Integer size, Integer isShow) {
        List<Long> userIds = null;
        if (StringUtils.isNotBlank(keyword)) {
            userIds = userService.getIdsByUsernameOrCompanyName(shId, keyword);
            if (userIds.isEmpty()) {
                return null;
            }
        }
        List<Long> includeExpertIds = null;
        List<Long> excludeExpertIds = null;
        if (tagId != null) {
            includeExpertIds = expertTagService.getExpertIdsByTagId(shId, tagId);
            if (includeExpertIds.isEmpty()) {
                return null;
            }
        } else if (isShow != null) {
            excludeExpertIds = expertTagService.getNotShowExpertIds(shId);
        }

        PageHelper.startPage(page, size);
        List<ZpExpertGuide> expertGuides = getGuideListFromDB(shId, userIds, includeExpertIds, publishStatus, excludeExpertIds);
        if (expertGuides.isEmpty()) {
            return null;
        }
        List<Long> expertIds = expertGuides.stream().map(ZpExpertGuide::getExpertId).collect(Collectors.toList());
        userIds = expertGuides.stream().map(ZpExpertGuide::getUserId).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userService.getByIds(userIds);
        Map<Long, ZpExpertInfo> expertInfoMap = expertQueryService.getExpertInfoMapByIds(expertIds);
        List<ExpertTagInfo> tagList = expertGuideMapper.getExpertTagNameByExpertIds(expertIds, isShow);

        List<ExpertGuideInfo> infoList = expertGuides.stream().map(e -> {
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            ZpExpertInfo expertInfo = expertInfoMap.getOrDefault(e.getExpertId(), new ZpExpertInfo());
            return getExpertGuideInfo(e, user, expertInfo, tagList, true);
        }).collect(Collectors.toList());

        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(expertGuides).getTotal()));
        map.put("list", infoList);
        return map;
    }

    @Override
    public Map<String, Object> getGuideListForPc(Integer shId, Integer tagId, String keyword, Integer page, Integer size) {
        List<Long> includeExpertIds = null;
        List<Long> excludeExpertIds = null;

        List<Long> limitUserIds = null;
        if (StringUtils.isNotBlank(keyword)) {
            limitUserIds = userService.getIdsByUsernameOrCompanyName(shId, keyword);
            if (limitUserIds.isEmpty()) {
                return new HashMap<>(0);
            }
        }

        if (tagId != null) {
            includeExpertIds = expertTagService.getExpertIdsByTagId(shId, tagId);
            if (includeExpertIds.isEmpty()) {
                return new HashMap<>(0);
            }
        } else {
            excludeExpertIds = expertTagService.getNotShowExpertIds(shId);
        }

        PageHelper.startPage(page, size);
        List<ZpExpertGuide> expertGuides = getGuideListFromDB(shId, limitUserIds, includeExpertIds, true, excludeExpertIds);
        if (expertGuides.isEmpty()) {
            return new HashMap<>(0);
        }
        List<Long> expertIds = expertGuides.stream().map(ZpExpertGuide::getExpertId).collect(Collectors.toList());
        List<Long> userIds = expertGuides.stream().map(ZpExpertGuide::getUserId).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userService.getByIds(userIds);
        Map<Long, ZpExpertInfo> expertInfoMap = expertQueryService.getExpertInfoMapByIds(expertIds);
        List<ExpertTagInfo> tagList = expertGuideMapper.getExpertTagNameByExpertIds(expertIds, 1);
        Map<Long, ExpertTagInfo> tagMap = tagList.stream().collect(Collectors.toMap(ExpertTagInfo::getExpertId, e -> e));

        List<ExpertGuideInfo> infoList = expertGuides.stream().map(e -> {
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            ZpExpertInfo expertInfo = expertInfoMap.getOrDefault(e.getExpertId(), new ZpExpertInfo());
            return getExpertGuideInfo(e, user, expertInfo, tagList, true);
        }).collect(Collectors.toList());

        List<HomeModuleItem> list = infoList.stream().map(e -> {
            ExpertTagInfo tagInfo = tagMap.get(e.getExpertId());
            e.setTagName(tagInfo == null ? null : tagInfo.getTagName());
            e.setCategorySn(tagInfo == null ? null : Integer.parseInt(tagInfo.getTagIds().split(",")[0]));
            HomeModuleItem item = e.toHomeModuleItem();
            JSONObject content = new JSONObject();
            content.put("positionalTitles", e.getPositionalTitles());
            content.put("education", e.getEducation());
            content.put("specialWork", e.getSpecialWork());
            content.put("expertNo", e.getExpertNo());
            content.put("companyName", e.getCompanyName());
            content.put("companyJob", e.getCompanyJob());
            item.setContent(content);
            return item;
        }).collect(Collectors.toList());

        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(expertGuides).getTotal()));
        map.put("list", list);
        return map;
    }

    @Override
    public ExpertGuideInfo getGuideDetail(Integer id) {
        ZpExpertGuide expertGuide = expertGuideMapper.selectByPrimaryKey(id);
        return getGuideDetailInfo(expertGuide);
    }

    @Override
    public ExpertGuideInfo getGuideDetail(Integer id, Integer shId) {
        ZpExpertGuide expertGuide = expertGuideMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(expertGuide == null, "风采不存在！");
        return getGuideDetailInfo(expertGuide);
    }

    private ExpertGuideInfo getGuideDetailInfo(ZpExpertGuide expertGuide) {
        ZpExpertInfo expertInfo = expertInfoMapper.selectByPrimaryKey(expertGuide.getExpertId());
        if (expertInfo == null || expertInfo.getDeleted()) {
            throw new ValidateException("风采已下线！");
        }
        XhyUser user = userService.getById(expertInfo.getUserId());

        List<ExpertTagInfo> tagList = expertGuideMapper.getExpertTagNameByExpertIds(Collections.singletonList(expertInfo.getId()), 1);

        return getExpertGuideInfo(expertGuide, user, expertInfo, tagList, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createGuide(ZpExpertGuide guide) {
        int maxSort = getGuideMaxSort(guide.getShId());
        guide.setSortOrder(maxSort + 1);
        guide.setCreateTime(new Date());
        guide.setUpdateTime(new Date());
        expertGuideMapper.insertSelective(guide);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGuide(ZpExpertGuide guide) {
        guide.setUpdateTime(new Date());
        expertGuideMapper.updateByPrimaryKeySelective(guide);
    }

    @Override
    public void guidePublish(Integer id, Boolean publishStatus) {
        ZpExpertGuide guide = new ZpExpertGuide();
        guide.setId(id);
        guide.setPublishStatus(publishStatus);
        guide.setUpdateTime(new Date());
        expertGuideMapper.updateByPrimaryKeySelective(guide);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void guideBatchPublish(Integer shId, List<Integer> ids, Boolean publishStatus) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        ZPExample example = new ZPExample(ZpExpertGuide.class);
        example.or()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("id", ids);

        ZpExpertGuide record = new ZpExpertGuide();
        record.setPublishStatus(publishStatus);
        record.setUpdateTime(new Date());
        expertGuideMapper.updateByExampleSelective(record, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void guideDelete(Integer id) {
        ZpExpertGuide expertGuide = expertGuideMapper.selectByPrimaryKey(id);
        expertGuideMapper.updateSortByDelete(expertGuide.getShId(), expertGuide.getSortOrder());
        expertGuideMapper.logicDeleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpertGuideByIds(Integer shId, List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        ZPExample example = new ZPExample(ZpExpertGuide.class);
        example.or()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("id", ids);

        ZpExpertGuide record = new ZpExpertGuide();
        record.setUpdateTime(new Date());
        record.setDeleted(true);

        expertGuideMapper.updateByExampleSelective(record, example);
        reSortGuide(shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGuideSort(Integer id, Integer sortOrder) {
        ZpExpertGuide expertGuide = expertGuideMapper.selectByPrimaryKey(id);
        int maxSort = expertGuideMapper.getGuideMaxSort(expertGuide.getShId());
        sortOrder = Math.min(sortOrder, maxSort);

        expertGuideMapper.updateSortByDelete(expertGuide.getShId(), expertGuide.getSortOrder());
        expertGuideMapper.updateSortByAdd(expertGuide.getShId(), sortOrder);

        expertGuide.setSortOrder(sortOrder);
        expertGuideMapper.updateByPrimaryKeySelective(expertGuide);
    }

    @Override
    public ExpertGuideInfo getGuideExist(Long expertId) {
        ZPExample example = new ZPExample(ZpExpertGuide.class);
        example.or().andEqualTo("expertId", expertId).andEqualTo("deleted", 0);
        ZpExpertGuide expertGuide = expertGuideMapper.selectByExampleLimitOne(example);
        if (expertGuide == null) {
            return null;
        }
        return getGuideDetail(expertGuide.getId());
    }

    @Override
    public ExpertGuideInfo getGuideExist(Long expertId, Integer shId) {
        ZPExample example = new ZPExample(ZpExpertGuide.class);
        example.or().andEqualTo("expertId", expertId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        ZpExpertGuide expertGuide = expertGuideMapper.selectByExampleLimitOne(example);
        if (expertGuide == null) {
            return null;
        }
        return getGuideDetail(expertGuide.getId(), shId);
    }

    @Override
    public void batchCreateGuide(Integer shId) {
        List<ExpertSimpleInfo> list = expertInfoMapper.getList(shId, null, null, null, null, null, null, null, null, null);
        ZPExample example = new ZPExample(ZpExpertGuide.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        List<ZpExpertGuide> expertGuideList = expertGuideMapper.selectByExample(example);
        List<Long> nowExpertId = expertGuideList.stream().map(ZpExpertGuide::getExpertId).collect(Collectors.toList());
        list.removeIf(e -> nowExpertId.contains(e.getId()));
        if (list.isEmpty()) {
            throw new ValidateException("生成失败，所有专家都已有风采");
        }
        int sortOrder = getGuideMaxSort(shId);
        List<ZpExpertGuide> guideList = new ArrayList<>();
        for (ExpertSimpleInfo expertSimpleInfo : list) {
            ZpExpertGuide expertGuide = new ZpExpertGuide();
            expertGuide.setExpertId(expertSimpleInfo.getId());
            expertGuide.setUserId(expertSimpleInfo.getUserId());
            expertGuide.setPublishStatus(false);
            expertGuide.setShId(shId);
            expertGuide.setThumbImg(expertSimpleInfo.getIdPhoto());
            expertGuide.setContentStyle(3);
            expertGuide.setSortOrder(++sortOrder);
            expertGuide.setCreateTime(new Date());
            expertGuide.setUpdateTime(new Date());
            guideList.add(expertGuide);
        }
        expertGuideMapper.batchInsertSelectiveWithoutGeneratedKeys(guideList);
        //官网导航缓存实际 key 带 siteId(PC_WEB_NAVIGATION:{shId}:{siteId})，必须按前缀批量删除
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":");
    }

    @Override
    public void batchUpdateThumbImg(Integer shId, List<Integer> ids, String thumbImg) {
        ZPExample example = new ZPExample(ZpExpertGuide.class);
        example.or()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("id", ids);

        ZpExpertGuide record = new ZpExpertGuide();
        record.setThumbImg(thumbImg);
        record.setUpdateTime(new Date());
        expertGuideMapper.updateByExampleSelective(record, example);
    }

    @Override
    public void guideSort(Integer shId, String sortBy) {
        AssertUtils.error(!Arrays.asList("username").contains(sortBy), "排序规则不支持！");
        List<ZpExpertGuide> guideList = getGuideListFromDB(shId, null, null, null, null);
        AtomicInteger i = new AtomicInteger(1);
        guideList = guideList.stream().sorted(this::sortByName)
                .map(guide -> {
                    ZpExpertGuide expertGuide = new ZpExpertGuide();
                    expertGuide.setId(guide.getId());
                    expertGuide.setSortOrder(i.getAndIncrement());
                    return expertGuide;
                }).collect(Collectors.toList());
        expertGuideMapper.batchUpdateSelective(guideList);
    }

    @Override
    public int deleteExpertGuideByExpertIds(Integer shId, List<Long> ids) {
        ZPExample example = new ZPExample(ZpExpertGuide.class);
        example.or().andIn("expertId", ids).andEqualTo("deleted", 0)
                .andEqualTo("shId", shId);
        ZpExpertGuide guide = new ZpExpertGuide();
        guide.setUpdateTime(new Date());
        guide.setDeleted(true);
        return expertGuideMapper.updateByExampleSelective(guide, example);
    }

    @Override
    public void deleteExpertGuideByExpertId(Long expertId) {
        ZPExample example = new ZPExample(ZpExpertGuide.class);
        example.or().andEqualTo("expertId", expertId).andEqualTo("deleted", 0);
        ZpExpertGuide expertGuide = expertGuideMapper.selectByExampleLimitOne(example);
        if (expertGuide != null) {
            guideDelete(expertGuide.getId());
        }
    }

    @Override
    public void reSortGuide(Integer shId) {
        ZPExample example = new ZPExample(ZpExpertGuide.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        example.selectProperties("id");
        List<ZpExpertGuide> expertGuides = expertGuideMapper.selectByExample(example);
        if (expertGuides.isEmpty()) {
            return;
        }
        AtomicInteger sort = new AtomicInteger(1);
        expertGuides.forEach(e -> e.setSortOrder(sort.getAndIncrement()));
        expertGuideMapper.batchUpdateSelective(expertGuides);
    }

    private List<ZpExpertGuide> getGuideListFromDB(Integer shId, List<Long> userIds, List<Long> includeExpertIds, Boolean publishStatus,
                                                     List<Long> excludeExpertIds) {
        return expertGuideMapper.getGuideList(shId, userIds, includeExpertIds, publishStatus, excludeExpertIds);
    }

    private int getGuideMaxSort(Integer shId) {
        return expertGuideMapper.getGuideMaxSort(shId);
    }

    private ExpertGuideInfo getExpertGuideInfo(ZpExpertGuide guide, XhyUser user, ZpExpertInfo expertInfo, List<ExpertTagInfo> tagList, boolean isList) {
        Map<Long, String> tagMap = tagList.stream().collect(Collectors.toMap(ExpertTagInfo::getExpertId, ExpertTagInfo::getTagName));
        ExpertGuideInfo guideInfo = new ExpertGuideInfo();
        BeanUtils.copyProperties(guide, guideInfo);
        guideInfo.setUsername(user.getUsername());
        guideInfo.setCompanyJob(user.getCompanyJob());
        guideInfo.setEducation(user.getEducation());
        guideInfo.setCompanyName(user.getCompanyName());
        guideInfo.setPositionalTitles(user.getPositionalTitles());
        if (StringUtils.isBlank(guideInfo.getThumbImg())) {
            guideInfo.setThumbImg(user.getIdPhoto());
        }
        guideInfo.setTagName(tagMap.get(guide.getExpertId()));
        guideInfo.setSpecialWork(user.getSpecialWork());
        guideInfo.setExpertNo(expertInfo.getExpertNo());
        if (!isList) {
            guideInfo.setContent(guideInfo.fullContent());
            guideInfo.setBriefIntroduction(expertInfo.getBriefIntroduction());
            if (guide.getContentStyle() == 3) {
                guideInfo.setWorkExperience(expertInfo.getWorkExperience());
                guideInfo.setAwardRecord(expertInfo.getAwardRecord());
                guideInfo.setPerformanceResults(expertInfo.getPerformanceResults());
                guideInfo.setTreatise(expertInfo.getTreatise());
            }
        }
        return guideInfo;
    }

    private int sortByName(ZpExpertGuide guide1, ZpExpertGuide guide2) {
        if (guide1.getUsername() == null && guide2.getUsername() == null) {
            return 0;
        }
        if (guide1.getUsername() == null) {
            return -1;
        }
        if (guide2.getUsername() == null) {
            return 1;
        }
        return Collator.getInstance(Locale.CHINA).compare(guide1.getUsername(), guide2.getUsername());
    }
}
