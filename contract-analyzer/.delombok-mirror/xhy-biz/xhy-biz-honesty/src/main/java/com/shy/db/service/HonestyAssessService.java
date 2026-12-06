package com.shy.db.service;

import com.shy.db.dto.HonestyUserScoreDto;
import com.shy.db.entity.ZpHonestyAssessIndicator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/17
 */
public interface HonestyAssessService {

    Map<String, Object> getAssessRecords(Integer shId, Integer page, Integer size);

    Map<String, Object> getAssessResults(Integer recordId, Integer page, Integer size, Integer shId);

    Map<String, Object> getPartakeMembers(Integer shId, Boolean partake, String key, Integer page, Integer size);

    Map<String, Object> getIndicators(Integer shId, Integer level, Integer parentId, Boolean enabled);

    void addIndicator(ZpHonestyAssessIndicator indicator, Integer shId);

    Map<String, Object> assessUsers(Integer shId, Integer recordId);

    void userPartake(Integer shId, List<Long> userId, Boolean partake);

    void updateIndicator(ZpHonestyAssessIndicator indicator, Integer shId);

    BigDecimal getTotalWeight(Integer shId);

    HonestyUserScoreDto getUserScore(Long userId, Integer recordId, Integer shId);

    void finishAssess(Integer recordId, Integer shId);

    void submitAssess(HonestyUserScoreDto userScore, Integer shId);

    void initIndicators(Integer shId);
}
