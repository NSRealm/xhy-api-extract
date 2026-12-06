package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyElectionSubject;
import org.apache.ibatis.annotations.Param;

public interface XhyElectionSubjectMapper extends CustomerMapper<XhyElectionSubject> {
    void deleteByElectionId(@Param("electionId") Long electionId);
}