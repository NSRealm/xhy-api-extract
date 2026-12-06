package com.shy.db.dao;

import com.shy.common.process.ProcessUserGroupBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProcessGroup;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyProcessGroupMapper extends CustomerMapper<XhyProcessGroup> {

    List<ProcessUserGroupBo> getUserGroupList(@Param("shId") Integer shId, @Param("type") Integer type, @Param("isExpert") Boolean isExpert);
}