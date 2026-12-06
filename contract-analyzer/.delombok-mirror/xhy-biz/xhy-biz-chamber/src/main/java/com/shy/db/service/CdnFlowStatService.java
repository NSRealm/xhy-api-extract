package com.shy.db.service;

import com.shy.db.vo.ChamberRecentFlowVo;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;

import java.util.Date;
import java.util.Map;

public interface CdnFlowStatService {

    ChamberRecentFlowVo getRecentYearFlow(Integer shId);

    Float getShFlowStatisByShId(Integer shId, String statisTime);

    Float getUsedCdnFlow();

    Map<String, Object> getShFlowsByShId(Integer shId, String startTime, String endTime, Integer page, Integer size);

    Object statShFlowsByShId(Integer shId, String startTime, String endTime);

    void saveCdnFlowInfo(Date statTime) throws TencentCloudSDKException;

}
