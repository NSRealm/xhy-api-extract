package com.shy.db.service;

import com.shy.db.entity.TkActivityDonate;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyUser;
import com.shy.db.vo.ZpActivityDonateUserNameList;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/18
 */
public interface ActivityDonateService {

    Map<String, Object> getDonateList(Integer shId, Integer activityId, int page, int rows, Integer confirmStatus);

    int delete(Integer id, Integer shId);

    int update(TkActivityDonate act);

    int add(TkActivityDonate act);

    List<ZpActivityDonateUserNameList> selectActivityDonateUserForReport(Integer activityId, Integer shId, Integer confirmStatus);

    void addUserInfoToActivityDonate(XhyUser user, TkPayNotify payNotify);

    String export(Integer shId, Integer activityId);

    TkActivityDonate getById(Integer id);
}

