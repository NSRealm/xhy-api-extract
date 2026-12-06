package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberSuggest;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpMemberSuggestMapper extends CustomerMapper<ZpMemberSuggest> {
}
