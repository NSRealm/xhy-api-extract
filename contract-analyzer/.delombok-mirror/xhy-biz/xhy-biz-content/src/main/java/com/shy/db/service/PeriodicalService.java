package com.shy.db.service;

import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpPeriodical;

import java.util.List;
import java.util.Map;

public interface PeriodicalService {

    Map<String, Object> getWxPeriodicalList(Integer shId, Integer page, Integer size, Long userId, Integer tagId, String keyword);

    ZpPeriodical getPeriodicalDetailById(Integer shId, Long id, Long userId);

    Integer addRecord(ZpPeriodical record);

    Integer updateRecord(ZpPeriodical record);

    /**
     * 管理端编辑会刊时按登录租户校验归属。
     */
    Integer updateRecord(ZpPeriodical record, Integer shId);

    Map<String, Object> getAdminPeriodicalList(Integer shId, Boolean online, Integer page, Integer size, Integer tagId, String title);

    Integer deleteRecord(Long id);

    /**
     * 管理端删除会刊时按登录租户校验归属。
     */
    Integer deleteRecord(Long id, Integer shId);

    List<XhyClassification> getPeriodicalTypeList(Integer shId);

    void toImg(Integer shId, Long id);

    List<ZpPeriodical> findByTagId(Integer shId, Integer tagId, Integer limit);
}
