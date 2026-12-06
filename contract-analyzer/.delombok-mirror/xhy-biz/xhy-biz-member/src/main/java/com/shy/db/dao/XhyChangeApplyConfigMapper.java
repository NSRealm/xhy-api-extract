package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyChangeApplyConfig;
import org.apache.ibatis.annotations.Param;

public interface XhyChangeApplyConfigMapper extends CustomerMapper<XhyChangeApplyConfig> {

    void updateAttachUrl(@Param("id") Integer id, @Param("attachUrl") String attachUrl);
}