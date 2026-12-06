package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyElectionUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyElectionUserMapper extends CustomerMapper<XhyElectionUser> {
    List<XhyElectionUser> findUsers(@Param("shId") Integer shId, @Param("electionId") Long electionId);

    void deleteByElectionId(@Param("electionId") Long electionId);
}