package com.shy.db.dao;

import com.shy.common.bo.ExpertCommentProcessLog;
import com.shy.common.dto.ProcessNodeUserBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProcessNodeUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyProcessNodeUserMapper extends CustomerMapper<XhyProcessNodeUser> {

}
