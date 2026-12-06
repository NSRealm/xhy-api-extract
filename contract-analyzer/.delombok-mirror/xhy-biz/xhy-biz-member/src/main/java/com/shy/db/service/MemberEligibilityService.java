package com.shy.db.service;

import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;

import java.util.List;
import java.util.Map;

/**
 * 会员资格判定（是否会员、是否享受会员价、手机号/单位名校验等）。
 */
public interface MemberEligibilityService {

    /**
     * 是否显示普通自助会费入口；保留已授权选中的会籍，不将联系人会籍作为本人会籍自动恢复。
     *
     * @param shId 当前协会
     * @param user 可信登录用户，已装配 memberInfos（含过期会籍和联络人关系）
     * @param hasAuthorizedFeeIdentity 是否已核实为单位管理员、单位账号或当前合法选中的会籍
     */
    boolean canShowMemberFeeEntry(Integer shId, XhyUser user, boolean hasAuthorizedFeeIdentity);

    /**
     * 当前工作单位会籍是否可作为自动缴费对象，与会费入口显隐分开判定。
     *
     * @param user 可信登录用户，已装配 memberInfos
     * @param companyMember 当前工作单位会籍
     * @param companyAuthorized 是否已核实为该目标单位的单位账号或管理员
     */
    boolean canPayCompanyMemberFee(Integer shId, XhyUser user, XhyMember companyMember, boolean companyAuthorized);

    boolean getIsMember(Long userId, boolean judgePrice);

    boolean getIsMember(UserFormDto userFormDto);

    Map<Long, Boolean> getIsMember(Integer shId, List<UserFormDto> userFormDtos);

    boolean getIsMemberByCompanyName(Integer shId, String companyName, Long userId);

    Map<String, XhyMember> getIsMemberByCompanyNames(Integer shId, List<String> companyNames);

    Boolean checkMobileIsMember(Integer shId, String mobile);

    Boolean checkUserInMembers(Long userId, List<Long> memberIds);

    XhyMember checkCompanyIsMember(Integer shId, String companyName, Boolean checkExpired);

    Boolean checkUserIdIsMember(Integer shId, Long userId);

    Boolean checkUserIdIsCompanyMember(Integer shId, Long userId);
}
