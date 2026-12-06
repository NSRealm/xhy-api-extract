package com.shy.db.service;

import com.shy.db.vo.MemberExpireInfo;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * 会费到期/预警会员查询与列表 enrichment。
 */
public interface MemberExpireQueryService {

    List<MemberExpireInfo> getMemberExpireList(Integer shId, Date expireTime, Long adminId, String keyword,
                                               Boolean expired, HttpServletRequest request, List<Long> memberIds,
                                               Integer jobId);

    List<MemberExpireInfo> queryExpiredMembers(Integer shId, Integer branchId, Date expireTime, String keyword,
                                               Boolean expired, Long adminId, String regionCode, Integer jobId);

    void enrichExpireList(Integer shId, List<MemberExpireInfo> members);

    int getExpiredCount(Integer shId, boolean expired, Integer adminBranch, Long adminId);

    int getExpiredCount(Integer shId, boolean expired, Integer adminBranch, Long adminId, Date expireEndTime,
                        Date overdueStartTime, Integer jobId);
}
