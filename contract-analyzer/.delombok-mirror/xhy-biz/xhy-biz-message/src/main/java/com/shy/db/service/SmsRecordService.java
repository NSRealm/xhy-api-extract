package com.shy.db.service;

import com.shy.db.bo.ZpSmsNoticeTimes;
import com.shy.db.entity.TkSmsRecord;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/11
 */
public interface SmsRecordService {

    List<ZpSmsNoticeTimes> selectNoticeNumberByThisYear(Integer shId, int type);

    TkSmsRecord getPopRecordByUserId(Long userId, Integer type);

    void updatePopStatus(Long userId, Integer type);
}
