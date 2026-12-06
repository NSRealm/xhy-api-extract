package com.shy.db.service.impl;

import com.shy.db.dao.XhySetupChecklistMapper;
import com.shy.db.entity.XhySetupChecklist;
import com.shy.db.service.SetupChecklistService;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

@Service
public class SetupChecklistServiceImpl implements SetupChecklistService {

    @Resource
    private XhySetupChecklistMapper checklistMapper;

    @Override
    public XhySetupChecklist getByShId(Integer shId) {
        ZPExample example = new ZPExample(XhySetupChecklist.class);
        example.and().andEqualTo("shId", shId);
        return checklistMapper.selectOneByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhySetupChecklist submit(XhySetupChecklist checklist) {
        Date now = new Date();
        XhySetupChecklist existing = getByShId(checklist.getShId());
        checklist.setStatus(1);
        checklist.setSubmitTime(now);
        checklist.setUpdateTime(now);
        if (existing == null) {
            checklist.setCreateTime(now);
            checklistMapper.insertSelective(checklist);
        } else {
            checklist.setId(existing.getId());
            checklist.setCreateTime(existing.getCreateTime());
            checklistMapper.updateByPrimaryKeySelective(checklist);
        }
        return getByShId(checklist.getShId());
    }
}
