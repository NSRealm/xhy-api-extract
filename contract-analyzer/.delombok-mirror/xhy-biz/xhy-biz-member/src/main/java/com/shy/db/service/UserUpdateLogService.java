package com.shy.db.service;

import com.shy.db.entity.ZpUserLogDetail;
import com.shy.db.entity.ZpUserModifyLog;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/21
 */
public interface UserUpdateLogService {


    Map<String, Object> getLogListByMemberId(Integer shId, Long memberId, Integer page, Integer size);

    List<ZpUserLogDetail> findLogDetailListByShId(Integer shId, Long logId);

    /**
     * 按日志 id 批量取字段级明细，返回 logId → 明细列表（没有明细的日志不出现在 map 里）。
     * 只读用途：不会像详情接口那样把日志置为已读，导出这类场景可直接调。
     */
    Map<Long, List<ZpUserLogDetail>> findLogDetailMapByLogIds(Integer shId, List<Long> logIds);

    int deleteLog(Long logId, Integer shId);

    int updateLog(ZpUserModifyLog record);

    void updateLogReadStatus(Long logId, Integer shId);

    int getUserModifyUnReadNum(Integer shId);

    Map<String,Object> userModifyLogs(Integer shId, String keyword, Integer page, Integer size);

    void batchRead(Integer shId, List<Long> logIds);

    List<ZpUserModifyLog> signUpModifyLogs(Integer shId, Long signUserId);
}
