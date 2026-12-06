package com.shy.db.service;

import com.shy.db.entity.TKHonestyWxEvaluate;
import com.shy.db.entity.TKHonestyWxTag;

import java.util.List;
import java.util.Map;


public interface UserHonestyWxService {

    List<TKHonestyWxTag> getWxHonestyTagList(Integer shId);

    Map<String, Object> getUserHonestyWxEvaluateList(Integer shId, Long userId);

    int addWxUserHonestyEvaluate(TKHonestyWxEvaluate record);

}
