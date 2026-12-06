package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyPayLog;
import com.shy.db.vo.WxPlatformPayFlowVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface XhyPayLogMapper extends CustomerMapper<XhyPayLog> {

    List<WxPlatformPayFlowVo> selectWxPlatformPayFlows(@Param("shId") Integer shId,
                                                       @Param("startTime") Date startTime,
                                                       @Param("endTime") Date endTime);
}
