package com.shy.db.service.impl;

import com.shy.db.bo.ZpSmsNoticeTimes;
import com.shy.db.dao.TkSmsRecordMapper;
import com.shy.db.entity.TkSmsRecord;
import com.shy.db.service.SmsRecordService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/11
 */
@Service
public class SmsRecordServiceImpl implements SmsRecordService {

    @Autowired
    private TkSmsRecordMapper smsRecordMapper;

    @Override
    public List<ZpSmsNoticeTimes> selectNoticeNumberByThisYear(Integer shId, int type) {
        return smsRecordMapper.selectNoticeNumberByThisYear(shId, type);
    }

    @Override
    public TkSmsRecord getPopRecordByUserId(Long userId, Integer type) {
        ZPExample example = new ZPExample(TkSmsRecord.class);
        example.or().andEqualTo("userId", userId).andEqualTo("type", type).andEqualTo("deleted", 0)
                .andEqualTo("popNotify", 0);
        return smsRecordMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void updatePopStatus(Long userId, Integer type) {
        ZPExample example = new ZPExample(TkSmsRecord.class);
        example.or().andEqualTo("userId", userId).andEqualTo("type", type).andEqualTo("deleted", 0);
        TkSmsRecord record = new TkSmsRecord();
        record.setPopNotify(true);
        smsRecordMapper.updateByExampleSelective(record, example);
    }

}
