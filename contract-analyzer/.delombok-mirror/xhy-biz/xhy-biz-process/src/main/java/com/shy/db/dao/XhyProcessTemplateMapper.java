package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProcessTemplate;
import org.apache.ibatis.annotations.Param;

public interface XhyProcessTemplateMapper extends CustomerMapper<XhyProcessTemplate> {
    void updateProcessCc(@Param("shId") Integer shId, @Param("templateId") Integer templateId, @Param("groupId") Long groupId);
}