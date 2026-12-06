package com.shy.db.service;

import com.shy.db.bo.ActivityTagSort;

import java.util.List;

/**
 * 报名用户标签子服务：报名人员活动标签的查询与排序。
 * 从 SignUpUserService 拆出。
 */
public interface SignUpTagService {

    /**
     * 查询活动下报名人员的标签分组统计。
     */
    List<ActivityTagSort> getExistTags(Integer shId, Long suId);

    /**
     * 按标签对报名人员进行排序（从 minSort 起递增）。
     */
    void sortByTag(Long suId, Long tagId, Integer minSort);

    /**
     * 调整单个报名人员的排序号。
     */
    void updateSort(Long signUserId, Integer sortOrder);

    /**
     * 清除报名人员的标签。
     */
    void clearTagId(Integer shId, Long signUserId);
}
