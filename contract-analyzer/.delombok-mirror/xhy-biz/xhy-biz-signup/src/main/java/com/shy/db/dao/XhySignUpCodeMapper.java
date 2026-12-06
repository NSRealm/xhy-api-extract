package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySignUpCode;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhySignUpCodeMapper extends CustomerMapper<XhySignUpCode> {
    int useCode(long codeId);
}
