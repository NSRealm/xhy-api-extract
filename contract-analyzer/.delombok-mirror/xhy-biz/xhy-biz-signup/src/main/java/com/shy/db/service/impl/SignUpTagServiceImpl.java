package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.bo.ActivityTagSort;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.SignUpTagService;
import com.shy.db.spi.activity.ActivityTagBo;
import com.shy.db.spi.activity.ActivityTagReadSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 报名用户标签子服务实现（自 SignUpUserServiceImpl 拆出）。
 */
@Service
public class SignUpTagServiceImpl implements SignUpTagService {

    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    // 报名人行级写原语下沉到支撑类（activity 域也直调它，不再经 SignUpUserService 门面，#4049 环1）
    @Autowired
    private SignUpUserWriteSupport signUpUserWriteSupport;
    @Autowired
    private ActivityTagReadSpi activityTagReadSpi;

    @Override
    public List<ActivityTagSort> getExistTags(Integer shId, Long suId) {
        return signUpUserMapper.getExistTags(shId, suId);
    }

    private void setTagSortRange(List<ActivityTagSort> tags) {
        if (tags.isEmpty()) {
            return;
        }
        List<Long> tagIds = tags.stream().map(ActivityTagSort::getTagId).collect(Collectors.toList());
        Map<Long, ActivityTagBo> tagMap = activityTagReadSpi.getByIds(tagIds);
        tags.removeIf(e -> !tagMap.containsKey(e.getTagId()));

        tags.forEach(e -> {
            ActivityTagBo activityTag = tagMap.getOrDefault(e.getTagId(), new ActivityTagBo());
            e.setTagName(activityTag.getTagName());
            e.setTagSort(activityTag.getSortOrder());
        });
        tags = tags.stream().sorted(Comparator.comparing(ActivityTagSort::getTagSort).reversed()).collect(Collectors.toList());
        ActivityTagSort tagSort = tags.get(0);
        tagSort.setMinSort(1);
        tagSort.setMaxSort(tagSort.getCount());
        for (int i = 1; i < tags.size(); i++) {
            ActivityTagSort before = tags.get(i - 1);
            ActivityTagSort cur = tags.get(i);
            cur.setMinSort(before.getMaxSort() + 1);
            cur.setMaxSort(cur.getMinSort() + cur.getCount() - 1);
        }
    }

    @Override
    public void sortByTag(Long suId, Long tagId, Integer minSort) {
        List<XhySignUpUser> list = signUpUserMapper.getBySuIdAndTagIdWithSort(suId, tagId);
        AtomicInteger sort = new AtomicInteger(minSort);
        list.forEach(e -> e.setSortOrder(sort.getAndIncrement()));
        if (!list.isEmpty()) {
            signUpUserMapper.batchUpdateSelective(list);
        }
    }

    @Override
    public void updateSort(Long signUserId, Integer sortOrder) {
        XhySignUpUser signUpUser = signUpUserMapper.selectByPrimaryKey(signUserId);
        if (signUpUser == null) {
            throw new ValidateException("未找到报名人员！");
        }
        // 前端未传排序号时直接给业务提示，避免 equals 空指针被包装成 534
        if (sortOrder == null) {
            throw new ValidateException("请输入排序号！");
        }
        if (sortOrder.equals(signUpUser.getSortOrder())) {
            return;
        }
        // 身份为多标签模型（xhy_sign_user_tag），tag_id 冗余列可能为空：取该人排序最靠前的身份作为排序分组，
        // 与列表「按身份排序」的口径保持一致
        Long tagId = signUpUser.getTagId();
        if (tagId == null || tagId == 0) {
            tagId = signUpUserMapper.getFirstTagIdBySignUserId(signUserId);
        }
        if (tagId == null) {
            throw new ValidateException("报名人员无活动标签，暂不支持排序！");
        }
        Long currentTagId = tagId;

        List<ActivityTagSort> existTags = getExistTags(signUpUser.getShId(), signUpUser.getSuId());
        setTagSortRange(existTags);

        ActivityTagSort activityTagSort = existTags.stream().filter(e -> e.getTagId().equals(currentTagId)).findAny().orElse(null);
        if (activityTagSort == null) {
            throw new ValidateException("未找到对应活动标签数据！");
        }
        if (sortOrder > activityTagSort.getMaxSort() || sortOrder < activityTagSort.getMinSort()) {
            throw new ValidateException("输入排序号不合法！");
        }
        List<XhySignUpUser> list = signUpUserMapper.getBySuIdAndTagIdWithSort(signUpUser.getSuId(), currentTagId);
        // 原排序号为空的脏数据按 0 处理，避免下面比较 NPE
        Integer originSort = signUpUser.getSortOrder() == null ? 0 : signUpUser.getSortOrder();
        AtomicInteger sort = new AtomicInteger(activityTagSort.getMinSort());
        list.forEach(e -> e.setSortOrder(sort.getAndIncrement()));
        list.forEach(e -> {
            Integer order = e.getSortOrder();
            if (order >= sortOrder) {
                e.setSortOrder(order + 1);
            }
            if (order > originSort) {
                e.setSortOrder(order - 1);
            }
        });
        list.forEach(e -> {
            if (e.getId().equals(signUserId)) {
                e.setSortOrder(sortOrder);
            }
        });
        list = list.stream().sorted(Comparator.comparing(XhySignUpUser::getSortOrder)).collect(Collectors.toList());
        sort.set(activityTagSort.getMinSort());
        list.forEach(e -> e.setSortOrder(sort.getAndIncrement()));
        if (!list.isEmpty()) {
            signUpUserMapper.batchUpdateSelective(list);
        }
    }

    @Override
    public void clearTagId(Integer shId, Long signUserId) {
        // 写实现下沉到 SignUpUserWriteSupport（对外签名不变）
        signUpUserWriteSupport.clearTagId(shId, signUserId);
    }
}
