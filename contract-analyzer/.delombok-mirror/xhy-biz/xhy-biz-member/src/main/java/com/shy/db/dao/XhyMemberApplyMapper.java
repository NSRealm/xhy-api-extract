package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyMemberApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyMemberApplyMapper extends CustomerMapper<XhyMemberApply> {

    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId,
                                              @Param("applySubject") String applySubject,
                                              @Param("offerApply") boolean offerApply);
}
