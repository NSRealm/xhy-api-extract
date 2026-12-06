package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyPointApply;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyPointApplyMapper extends CustomerMapper<XhyPointApply> {

    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId, @Param("applySubject") String applySubject);
}