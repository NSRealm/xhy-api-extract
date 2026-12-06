package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyMemberCertChange;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyMemberCertChangeMapper extends CustomerMapper<XhyMemberCertChange> {

    List<XhyMemberCertChange> getLastChanges(@Param("shId") Integer shId, @Param("mcIds") List<Long> mcIds);

    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId, @Param("applySubject") String applySubject);
}