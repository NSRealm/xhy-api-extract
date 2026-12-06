package com.shy.db.service;

import com.shy.db.entity.TkActivityPrize;
import com.shy.db.entity.TkActivityPrizeUser;
import com.shy.db.vo.PrizeItemVo;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
public interface ActivityPrizeUserService {

    List<TkActivityPrizeUser> getList(int shId, int activityId, int prizeId);

    List<TkActivityPrizeUser> getListAll(int shId, int activityId);

    int deleteLogic(Integer id, Integer shId);

    List<TkActivityPrizeUser> getPrizeUserListBatch(TkActivityPrizeUser prizeUser, Integer reserveNum, String agendaNum);

    List<Map<String, Object>> findPrizeUserNum(Boolean isMember, Integer activityId, Integer shId);

    List<PrizeItemVo> findPrizeUseList(Integer activityId, String prizeLevel, Integer shId);

    int getCountByUserId(Integer shId, Integer activityId, Long actUserId);

    List<TkActivityPrize> getByActUserId(Integer activityId, Long actUserId);

    TkActivityPrizeUser getPrizeUserInfo(Integer shId, Long myUserId, Integer activityId, boolean withPrizeName);

    void receivePrize(Integer shId, Long myUserId, Integer activityId);

    String exportResult(Integer activityId, String prizeLevel, Integer shId);

    TkActivityPrizeUser getUserPrizeInfo(Integer shId, Integer prizeUserId);

    void receivePrize(Integer shId, Integer prizeUserId);
}
