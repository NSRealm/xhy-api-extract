package com.shy.db.service;

import com.shy.db.entity.XhyPeriodicalList;

public interface PeriodicalListService {

    void saveOrUpdate(XhyPeriodicalList periodicalList);

    void delete(Long id, Integer shId);

    XhyPeriodicalList getDetail(Integer shId);

}
