package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpQuestionnaireVote;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpQuestionnaireVoteMapper extends CustomerMapper<ZpQuestionnaireVote> {
}