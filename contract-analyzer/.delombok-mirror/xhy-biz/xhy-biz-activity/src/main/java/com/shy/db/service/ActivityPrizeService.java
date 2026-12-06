package com.shy.db.service;

import com.shy.db.entity.TkActivityPrize;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
public interface ActivityPrizeService {

    List<TkActivityPrize> getList(int shId, int activityId);

    int add(TkActivityPrize prize);

    int update(TkActivityPrize prize);

    int deleteLogic(Integer id, Integer shId);

    TkActivityPrize getDetail(Integer id);

    void move(Integer id, Integer sortOrder, Integer shId);
}
