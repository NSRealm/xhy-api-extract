package com.shy.db.service.impl;

import com.shy.db.dao.XhyGlobalProcessConfigMapper;
import com.shy.db.entity.XhyGlobalProcessConfig;
import com.shy.db.service.ProcessConfigReadService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class ProcessConfigReadServiceImpl implements ProcessConfigReadService {

    @Resource
    private XhyGlobalProcessConfigMapper processConfigMapper;

    @Override
    public XhyGlobalProcessConfig getProcessConfig(Integer shId) {
        return processConfigMapper.selectByPrimaryKey(shId);
    }
}
