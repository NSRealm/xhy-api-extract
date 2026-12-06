package com.shy.db.dao;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpLogin;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author jwb
 */
@Mapper
public interface ZpLoginMapper extends CustomerMapper<ZpLogin> {

    XhyPrincipal getById4Principal(@Param("id") Long id);

    Integer statLoginData(@Param("shId") Integer shId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    List<Map<String, Object>> statLoginDataList(@Param("shId") Integer shId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    void cleanMemberId(@Param("userId") Long userId);
}