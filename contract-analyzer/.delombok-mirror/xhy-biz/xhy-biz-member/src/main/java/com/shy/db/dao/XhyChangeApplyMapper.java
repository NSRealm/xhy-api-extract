package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyChangeApply;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyChangeApplyMapper extends CustomerMapper<XhyChangeApply> {

    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId, @Param("applySubject") String applySubject);
}