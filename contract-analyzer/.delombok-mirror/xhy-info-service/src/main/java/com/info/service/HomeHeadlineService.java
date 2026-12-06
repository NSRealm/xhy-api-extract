package com.info.service;

import com.info.entity.bo.XhyHomeHeadlineBo;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface HomeHeadlineService {

    Map<String, Object> getHomeHeadlineListByShId(Integer onlineStatus, Integer shId, int page, int size);

    int onlineRecord(List<Long> id, Integer shId, Integer online);

    int deleteRecord(List<Long> id, Integer shId);

    int updateRecord(XhyHomeHeadlineBo record);

    int addRecord(XhyHomeHeadlineBo record);

    List<XhyHomeHeadlineBo> getListForWxHome(Integer shId);

    void addDonateToHeadline(Integer shId, Integer activityId, String username, String jobName,
                             String money, String note);

    int addHeadline(Integer shId, String linkId, String title, int type);

    void addMemberFee(Integer shId, Long memberId, String money, String username, String jobName, Date joinTime);

    XhyHomeHeadlineBo getDetailById(Long id);

    /**
     * 管理端按登录协会查头条详情，先校验归属
     */
    XhyHomeHeadlineBo getDetailById(Integer shId, Long id);

    void deleteByLinkId(String linkId, int type, Integer shId);

    void updatePublishStatusByLinkId(Integer shId, Integer linkId, int type, Integer publishStatus);

    List<XhyHomeHeadlineBo> getHomeHeadlineByShId(Integer shId);
}
