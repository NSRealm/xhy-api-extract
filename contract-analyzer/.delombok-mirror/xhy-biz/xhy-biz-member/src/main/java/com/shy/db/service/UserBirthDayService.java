package com.shy.db.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
public interface UserBirthDayService {

    Integer getBirthdayUserCount(Integer shId, Integer before, Integer after);

    /**
     * 生日提醒列表（保持原行为：会员视图）
     */
    Map<String, Object> getList(Integer shId, Date month, Integer page, Integer size);

    /**
     * 生日提醒列表（支持视图切换）
     *
     * @param viewType 视图类型：1 会员（默认，xhy_member_user 人员）；2 任职（xhy_member_offer 在任人员）
     */
    Map<String, Object> getList(Integer shId, Date month, Integer page, Integer size, Integer viewType);

    /**
     * 生日提醒列表（视图 + 可选职务筛选）
     *
     * @param jobIds 会员视图为会员等级 jobId；任职视图为任职职务 jobId；空则不按职务筛
     */
    Map<String, Object> getList(Integer shId, Date month, Integer page, Integer size, Integer viewType,
                                List<Integer> jobIds);

    void processBirthday(Integer shId, Long userId, String note);
}
