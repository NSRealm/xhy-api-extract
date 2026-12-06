package com.shy.db.dao;

import com.shy.common.vo.UserVo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.vo.ReceiptSendUserVO;
import com.shy.db.vo.UserSmsSendVO;
import com.shy.db.vo.KeywordUserCompanyVo;
import com.shy.db.vo.StaffMemberCandidateVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Mapper
public interface XhyMemberUserMapper extends CustomerMapper<XhyMemberUser> {
    List<XhyMember> getMemberInfoByUserId(@Param("userId") Long userId);

    List<Long> getDelegateMemberIdsByKeyword(@Param("shId") Integer shId, @Param("keyword") String keyword,
                                     @Param("field") String field,
                                     @Param("searchCompany") boolean searchCompany, @Param("memberType") Integer memberType);

    /**
     * 员工身份关键词搜索第一步：关键词命中的用户及其所属单位（反向查询，不依赖 company_id 索引）
     */
    List<KeywordUserCompanyVo> selectKeywordUserCompanies(@Param("shId") Integer shId,
                                                          @Param("field") String field,
                                                          @Param("keyword") String keyword);

    /**
     * 员工身份关键词搜索第二步：候选单位（未结算、公司存在、无 member_user 记录），companyIds 分批传入
     */
    List<StaffMemberCandidateVo> selectStaffMemberCandidates(@Param("shId") Integer shId,
                                                             @Param("companyIds") List<Long> companyIds);

    /**
     * 员工身份关键词搜索：按单位名称搜索分支
     */
    List<Long> getStaffMemberIdsBySearchCompany(@Param("shId") Integer shId,
                                                @Param("keyword") String keyword);


    List<Long> getContactMemberIdsByKeyword(@Param("shId") Integer shId, @Param("keyword") String keyword,
                                     @Param("field") String field,
                                     @Param("searchCompany") boolean searchCompany, @Param("memberType") Integer memberType);

    List<Long> getUserIdsByAdminId(@Param("shId") Integer shId, @Param("adminId") Long adminId);


    List<Long> getMemberIdsByJobIds(@Param("shId") Integer shId, @Param("jobIds") List<Integer> jobIds, @Param("memberType") Integer memberType);

    List<XhyMember> getMemberInfoByUserIds(@Param("userIds") List<Long> userIds);

    void deleteByMemberIdAndUserId(@Param("userIds") List<Long> userIds, @Param("memberId") Long memberId);

    List<UserVo> getPrimaryUsers(@Param("shId") Integer shId, @Param("memberIds") List<Long> memberIds);

    List<UserVo> getConcatUsers(@Param("shId") Integer shId, @Param("memberIds") List<Long> memberIds);

    int updateContactTag(@Param("shId") Integer shId, @Param("memberId") Long memberId, @Param("userId") Long userId, @Param("tagId") Integer tagId);

    List<Long> getUsersByCompanyId(@Param("shId") Integer shId, @Param("companyId") Long companyId);

    List<XhyMemberUser> getByMemberIds(@Param("memberIds") List<Long> memberIds);

    /**
     * 会费到期类自动通知的接收人
     *
     * @param userType 单位会员过滤：1 代表人、3 联络人；null 表示代表人与联络人均通知
     */
    List<UserSmsSendVO> getMemberShipNoticeContacts(@Param("shId") Integer shId,
                                                    @Param("expireDate") String expireDate,
                                                    @Param("userType") Integer userType);

    XhyUser getDelegateUser(@Param("memberId") Long memberId);

    List<XhyUser> getContactUsers(@Param("memberId") Long memberId);

    List<XhyUser> getContactUsersByMemberIds(@Param("memberIds") List<Long> memberIds,
                                             @Param("contactTagId") Integer contactTagId,
                                             @Param("loginUserIds") List<Long> loginUserIds,
                                             @Param("registered") Boolean registered,
                                             @Param("registerUserIds") List<Long> registerUserIds);

    List<XhyUser> getDelegateUserByMemberIds(@Param("memberIds") List<Long> memberIds,
                                             @Param("memberType") Integer memberType,
                                             @Param("noticeUserType") Integer noticeUserType,
                                             @Param("loginUserIds") List<Long> loginUserIds,
                                             @Param("registered") Boolean registered,
                                             @Param("registerUserIds") List<Long> registerUserIds);

    List<Long> getAllMemberUserIds(@Param("shId") Integer shId);

    /**
     * 协会下用户对应的代表会籍：优先取本人/代表人直连会籍；无直连会籍时取联络人会籍；同一层多会籍取最小 memberId。
     */
    List<XhyMemberUser> listUserMemberPairsByShId(@Param("shId") Integer shId);

    List<ReceiptSendUserVO> getUnLoginMembers(@Param("shId") Integer shId,
                                              @Param("loginMemberIds") List<Long> loginMemberIds, @Param("memberIds") List<Long> memberIds,
                                                      @Param("branchId") Integer branchId,
                                                      @Param("tagIds") List<Integer> tagIds, @Param("adminId") Long adminId,
                                                      @Param("memberType") Integer memberType, @Param("userTypes") List<Integer> userTypes,
                                                      @Param("loginUserIds") List<Long> loginUserIds, @Param("registered") Boolean registered,
                                                      @Param("registerUserIds") List<Long> registerUserIds,
                                                      @Param("contactTagId") Integer contactTagId);

    List<ReceiptSendUserVO> getMembersByExpired(@Param("shId") Integer shId, @Param("expired") Integer expired, @Param("memberIds") List<Long> memberIds,
                                                @Param("expireTime") Date expireTime, @Param("memberType") Integer memberType, @Param("branchId") Integer branchId,
                                                @Param("tagIds") List<Integer> tagIds, @Param("adminId") Long adminId,
                                                @Param("userTypes") List<Integer> userTypes, @Param("loginUserIds") List<Long> loginUserIds,
                                                @Param("registered") Boolean registered, @Param("registerUserIds") List<Long> registerUserIds,
                                                @Param("contactTagId") Integer contactTagId);

    List<ReceiptSendUserVO> getActivityUserList(@Param("shId") Integer shId, @Param("memberIds") List<Long> memberIds,
                                                @Param("registered") Boolean registered, @Param("adminBranch") Integer adminBranch,
                                                @Param("tagIds") List<Integer> tagIds, @Param("adminId") Long adminId,
                                                @Param("memberType") Integer memberType, @Param("registerMemberIds") ArrayList<Long> registerMemberIds,
                                                @Param("userTypes") List<Integer> userTypes, @Param("loginUserIds") List<Long> loginUserIds,
                                                @Param("registerUserIds") List<Long> registerUserIds,
                                                @Param("contactTagId") Integer contactTagId);
}
