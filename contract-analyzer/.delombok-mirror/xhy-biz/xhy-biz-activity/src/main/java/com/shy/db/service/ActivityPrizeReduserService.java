package com.shy.db.service;

import com.shy.db.entity.TkActivityPrizeReduser;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
public interface ActivityPrizeReduserService {

    List<Long> selectListByPrizeId(Integer shId, Integer prizeId);

    List<Long> selectUserIdListByActivityId(Integer shId, Integer activityId);

    void deleteByUserIdActivityId(Long checkUserId, Integer shId, Integer activityId);

    List<TkActivityPrizeReduser> getList(int shId, int activityId);

    int add(TkActivityPrizeReduser prize);

    int deleteLogic(Integer id, Integer shId);

}
