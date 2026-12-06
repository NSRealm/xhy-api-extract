package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyElectionOptions;
import org.apache.ibatis.annotations.Param;

public interface XhyElectionOptionsMapper extends CustomerMapper<XhyElectionOptions> {
    void deleteByElectionId(@Param("electionId") Long electionId);
}