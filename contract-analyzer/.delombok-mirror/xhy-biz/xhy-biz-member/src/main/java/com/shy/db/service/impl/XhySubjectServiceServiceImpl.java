package com.shy.db.service.impl;

import com.shy.db.dao.XhySubjectServiceMapper;
import com.shy.db.entity.XhySubjectService;
import com.shy.db.service.XhySubjectServiceService;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class XhySubjectServiceServiceImpl implements XhySubjectServiceService {

    private final XhySubjectServiceMapper subjectServiceMapper;

    public XhySubjectServiceServiceImpl(XhySubjectServiceMapper subjectServiceMapper) {
        this.subjectServiceMapper = subjectServiceMapper;
    }

    @Override
    public XhySubjectService getSubjectServiceByType(Integer shId, Integer type) {
        ZPExample example = new ZPExample(XhySubjectService.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andEqualTo("subjectType", type);
        return subjectServiceMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void addOrUpdateSubjectService(Integer shId, Integer type, Integer serviceId) {
        XhySubjectService record = new XhySubjectService();
        record.setServiceId(serviceId);
        Date now = new Date();
        record.setUpdateTime(now);

        XhySubjectService subjectService = getSubjectServiceByType(shId, type);
        if (subjectService == null) {
            record.setShId(shId);
            record.setSubjectType(type);
            record.setCreateTime(now);
            record.setDeleted(false);
            subjectServiceMapper.insertUseGeneratedKeys(record);
        } else {
            record.setId(subjectService.getId());
            subjectServiceMapper.updateByPrimaryKeySelective(record);
        }
    }
}
