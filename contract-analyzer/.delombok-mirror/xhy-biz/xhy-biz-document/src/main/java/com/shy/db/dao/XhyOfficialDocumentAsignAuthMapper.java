package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyOfficialDocumentAsignAuth;
import org.apache.ibatis.annotations.Param;

public interface XhyOfficialDocumentAsignAuthMapper extends CustomerMapper<XhyOfficialDocumentAsignAuth> {

    /** 按协会取授权行（uk_sh 等值 1 行） */
    XhyOfficialDocumentAsignAuth selectByShId(@Param("shId") Integer shId);
}
