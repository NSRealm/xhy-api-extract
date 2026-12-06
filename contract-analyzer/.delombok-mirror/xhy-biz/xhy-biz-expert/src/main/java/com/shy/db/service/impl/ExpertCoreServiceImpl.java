package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.event.ExpertCertMcRelinkEvent;
import com.shy.common.event.MemberCertCreateEvent;
import com.shy.common.event.MemberCertDeleteEvent;
import com.shy.common.vo.ExpertReviewVo;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.ExpertStatusEnum;
import com.shy.db.service.ExpertCoreService;
import com.shy.db.service.ExpertGuideService;
import com.shy.db.service.ExpertQueryService;
import com.shy.db.service.ExpertTagService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class ExpertCoreServiceImpl implements ExpertCoreService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertCoreServiceImpl.class);
    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private ExpertTagService expertTagService;
    @Autowired
    private ExpertGuideService expertGuideService;
    // 只读查询下沉到 ExpertQueryService（mapper-only）：ExpertGuideService 不再依赖本类，环4 已断（#4049）
    @Autowired
    private ExpertQueryService expertQueryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ZpExpertInfo expertInfo = expertInfoMapper.selectByPrimaryKey(id);
        expertInfoMapper.logicDeleteById(id);
        expertInfoMapper.updateSortByDelete(expertInfo.getShId(), expertInfo.getSortOrder());
        expertTagService.deleteExpertTags(Collections.singletonList(id));
        expertGuideService.deleteExpertGuideByExpertId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(Integer shId, List<Long> ids) {
        expertTagService.deleteExpertTags(ids);
        reSortExpert(shId);
        int update = expertGuideService.deleteExpertGuideByExpertIds(shId, ids);
        if (update > 0) {
            expertGuideService.reSortGuide(shId);
        }
        deleteExpertByIds(ids);
    }

    @Override
    public ZpExpertInfo getByUserId(Long userId) {
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey());
        return expertInfoMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpExpertInfo getByUserIdAndShId(Long userId, Integer shId) {
        if (userId == null || userId <= 0 || shId == null) {
            return null;
        }
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andEqualTo("userId", userId).andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey());
        return expertInfoMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<Long, ZpExpertInfo> getExpertMapByUserIds(List<Long> existUserIds) {
        if (existUserIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andIn("userId", existUserIds).andEqualTo("deleted", 0).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey());
        return expertInfoMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpExpertInfo::getUserId, e -> e, (a, b) -> a));
    }

    @Override
    public Map<Long, ZpExpertInfo> getExpertInfoMapByIds(List<Long> expertIds) {
        // 实现已下沉到 ExpertQueryService（mapper-only，供 ExpertGuideService 直用，切断环4）
        return expertQueryService.getExpertInfoMapByIds(expertIds);
    }

    @Override
    public ZpExpertInfo getExpertById(Long id) {
        return expertInfoMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<ZpExpertInfo> getExpertByIds(Integer shId, List<Long> expertIds) {
        if (expertIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.and().andEqualTo("shId", shId).andIn("id", expertIds).andEqualTo("deleted", false).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey());
        return expertInfoMapper.selectByExample(example);
    }

    @Override
    public List<ExpertReviewVo> getExpertReviewsByIds(Integer shId, List<Long> expertIds) {
        return expertInfoMapper.getExpertReviewsByIds(shId, expertIds);
    }

    @Override
    public List<ZpExpertInfo> findByExpertNos(Integer shId, List<String> expertNos) {
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.and().andEqualTo("shId", shId).andIn("expertNo", expertNos).andEqualTo("deleted", false).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey());
        return expertInfoMapper.selectByExample(example);
    }

    @Override
    public void batchUpdate(List<ZpExpertInfo> expertInfos) {
        expertInfoMapper.batchUpdateSelective(expertInfos);
    }

    @Override
    public List<ZpExpertInfo> findWithOutExpertNo(Integer shId, List<Long> expertInfoIds) {
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.and().andEqualTo("shId", shId).andIn("id", expertInfoIds).andEqualTo("deleted", false).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey()).andCondition(" (expert_no is null or expert_no = \'\') ");
        return expertInfoMapper.selectByExample(example);
    }

    @Override
    public List<ExpertSimpleInfo> getByIds(Integer shId, List<Long> expertIds) {
        Map<Long, ZpExpertInfo> expertInfoMap = getExpertInfoMapByIds(expertIds);
        List<Long> userIds = expertInfoMap.values().stream().map(ZpExpertInfo::getUserId).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userService.getByIds(userIds);
        Map<Long, String> map = expertTagService.getExpertTagNameMap(shId, expertIds);
        return expertInfoMap.values().stream().map(e -> {
            ExpertSimpleInfo info = new ExpertSimpleInfo();
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            BeanUtils.copyProperties(user, info);
            info.setId(e.getId());
            info.setUserId(e.getUserId());
            info.setTagNames(map.get(e.getId()));
            return info;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ExpertSimpleInfo> getByUsername(Integer shId, String keyword) {
        List<Long> userIds = userService.getIdsByUsername(shId, keyword);
        List<Long> ids = getExpertIdsByUserIds(shId, userIds);
        return getByIds(shId, ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatusById(Long expertId, ExpertStatusEnum statusEnum) {
        if (ExpertStatusEnum.NORMAL.equals(statusEnum)) {
            ZpExpertInfo expertInfo = expertInfoMapper.selectByPrimaryKey(expertId);
            if (expertInfo == null) {
                return false;
            }
            checkExpertExist(expertInfo.getUserId());
        }
        ZpExpertInfo expertInfo = new ZpExpertInfo();
        expertInfo.setId(expertId);
        expertInfo.setStatus(statusEnum.getKey());
        boolean isSuc = expertInfoMapper.updateByPrimaryKeySelective(expertInfo) > 0;
        if (isSuc) {
            ZpExpertInfo expert = expertInfoMapper.selectByPrimaryKey(expertId);
            switch (statusEnum) {
            case DEPART: 
                expertInfoMapper.updateSortByDelete(expert.getShId(), expert.getSortOrder());
                expertGuideService.deleteExpertGuideByExpertId(expertId);
                break;
            case NORMAL: 
                expertInfoMapper.updateSortByAdd(expert.getShId(), expert.getSortOrder());
                break;
            default: 
                break;
            }
        }
        return isSuc;
    }

    @Override
    public Integer getMaxSort(Integer shId) {
        return expertInfoMapper.getMaxSort(shId) + 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSort(Long id, Integer sortOrder) {
        ZpExpertInfo expertInfo = expertInfoMapper.selectByPrimaryKey(id);
        Integer maxSort = getMaxSort(expertInfo.getShId());
        sortOrder = Math.min(sortOrder, maxSort);
        expertInfoMapper.updateSortByDelete(expertInfo.getShId(), expertInfo.getSortOrder());
        expertInfoMapper.updateSortByAdd(expertInfo.getShId(), sortOrder);
        expertInfo.setSortOrder(sortOrder);
        expertInfoMapper.updateByPrimaryKeySelective(expertInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAllExpertSort(Integer shId) {
        List<ExpertSimpleInfo> list = expertInfoMapper.getList(shId, null, null, null, null, null, null, null, null, null);
        AtomicInteger sortOrder = new AtomicInteger(1);
        List<ZpExpertInfo> updateExpertList = list.stream().map(e -> {
            ZpExpertInfo info = new ZpExpertInfo();
            info.setId(e.getId());
            info.setSortOrder(sortOrder.getAndIncrement());
            return info;
        }).collect(Collectors.toList());
        expertInfoMapper.batchUpdateSelective(updateExpertList);
    }

    @Override
    public void updateMcId(Integer shId, List<ZpMemberCert> mcs) {
        List<Long> userIds = mcs.stream().map(ZpMemberCert::getUserId).filter(Objects::nonNull).filter(e -> e > 0).collect(Collectors.toList());
        Map<Long, ZpExpertInfo> expertInfoMap = getExpertMapByUserIds(userIds);
        mcs.forEach(e -> {
            ZpExpertInfo expertInfo = expertInfoMap.get(e.getUserId());
            if (expertInfo != null) {
                expertInfo.setMcId(e.getId());
            }
        });
        if (!expertInfoMap.isEmpty()) {
            expertInfoMapper.batchUpdateSelective(new ArrayList<>(expertInfoMap.values()));
        }
    }

    @Override
    public void reSortExpert(Integer shId) {
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey());
        example.setOrderByClause("sort_order");
        example.selectProperties("id");
        List<ZpExpertInfo> expertInfos = expertInfoMapper.selectByExample(example);
        if (expertInfos.isEmpty()) {
            return;
        }
        AtomicInteger sort = new AtomicInteger(1);
        expertInfos.forEach(e -> e.setSortOrder(sort.getAndIncrement()));
        expertInfoMapper.batchUpdateSelective(expertInfos);
    }

    @EventListener(MemberCertCreateEvent.class)
    public void updateCertAward(MemberCertCreateEvent event) {
        Long expertId = event.getExpertId();
        if (expertId == null) {
            return;
        }
        ZpExpertInfo expertInfo = new ZpExpertInfo();
        expertInfo.setId(expertId);
        expertInfo.setMcId(event.getMemberCertId());
        expertInfo.setUpdateTime(new Date());
        expertInfoMapper.updateByPrimaryKeySelective(expertInfo);
    }

    @EventListener(MemberCertDeleteEvent.class)
    public void clearMcId(MemberCertDeleteEvent event) {
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andIn("mcId", event.getMcIds()).andEqualTo("shId", event.getShId());
        ZpExpertInfo expertInfo = new ZpExpertInfo();
        expertInfo.setMcId(0L);
        expertInfo.setUpdateTime(new Date());
        expertInfoMapper.updateByExampleSelective(expertInfo, example);
    }

    @EventListener(ExpertCertMcRelinkEvent.class)
    public void onExpertCertMcRelink(ExpertCertMcRelinkEvent event) {
        if (CollUtil.isEmpty(event.getLinks())) {
            return;
        }
        List<ZpMemberCert> mcs = event.getLinks().stream().map(link -> {
            ZpMemberCert mc = new ZpMemberCert();
            mc.setUserId(link.getUserId());
            mc.setId(link.getMcId());
            return mc;
        }).collect(Collectors.toList());
        updateMcId(event.getShId(), mcs);
    }

    private void deleteExpertByIds(List<Long> ids) {
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andIn("id", ids);
        ZpExpertInfo expertInfo = new ZpExpertInfo();
        expertInfo.setDeleted(true);
        expertInfo.setUpdateTime(new Date());
        expertInfoMapper.updateByExampleSelective(expertInfo, example);
    }

    private List<Long> getExpertIdsByUserIds(Integer shId, List<Long> userIds) {
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("status", ExpertStatusEnum.NORMAL.getKey()).andIn("userId", userIds);
        return expertInfoMapper.selectByExample(example).stream().map(ZpExpertInfo::getId).collect(Collectors.toList());
    }

    private void checkExpertExist(Long userId) {
        if (userId == null) {
            return;
        }
        ZpExpertInfo expertInfo = getByUserId(userId);
        if (expertInfo != null) {
            log.error("专家已存在,userId:{}", userId);
            throw new ValidateException("专家已存在!");
        }
    }
}
