package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpCertPage;
import org.apache.ibatis.annotations.Param;

public interface ZpCertPageMapper extends CustomerMapper<ZpCertPage> {

    void deletePages(@Param("certId") Integer certId, @Param("shId") Integer shId, @Param("needIds") String needIds);
}