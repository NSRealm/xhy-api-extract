package com.shy.db.service;

import com.shy.common.vo.MemberListItem;
import com.shy.db.entity.XhyMember;
import com.shy.db.vo.StaffVo;

import java.util.List;
import java.util.Map;

/**
 * 单位员工、入驻审核列表及单位关联任职查询。
 */
public interface MemberStaffService {

    Map<String, Object> getSettleUserList(Integer shId, Integer branchId, Integer page, Integer limit,
                                            String keyword, String field);

    Map<String, Object> staffList(Integer shId, Long companyId, String keyword, Integer pageNum, Integer pageSize);

    Map<String, Object> personalMembers(Integer shId, Long companyId, String keyword, Integer page, Integer size);

    Map<String, Object> staffListWithApplyInfo(Integer shId, Long companyId, String keyword, Integer page, Integer size);

    Map<String, Object> getOfferListByLinkId(Long memberId, Integer page, Integer size, Integer shId);

    Map<Long, List<MemberListItem>> getOfferByLinkIds(Integer shId, List<Long> memberIds);

    XhyMember getMemberInfoWithStaff(Integer shId, Long userId, Long memberId);
}
