package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.itfc.DisposeJobName;
import com.shy.common.dto.CompanyRegisterDto;
import com.shy.common.dto.export.CompanyExportDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.vo.UserVo;
import com.shy.db.bo.UserSearchBo;
import com.shy.db.dto.ActivityMemberNoticeQueryDto;
import com.shy.db.dto.LoginByEmailDto;
import com.shy.db.dto.ReceiptNoticeMemberFilterDto;
import com.shy.db.dto.ReceiptUserListQueryDto;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.vo.CertOwnerVo;
import com.shy.db.vo.ReceiptSendUserVO;
import com.shy.db.vo.UserCardInfoVo;
import com.shy.db.vo.UserManageVo;
import com.shy.db.vo.UserSmsSendVO;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface MemberUserService {

    XhyMemberUser getMemberUserByUserIdAndMemberId(Long memberId, Long userId);

    List<XhyMemberUser> getContactUsers(Integer shId, Long memberId);

    void batchInsertMemberUser(List<XhyMemberUser> memberUsers);

    void setMemberInfos(XhyUser user);

    void setMemberInfos(List<XhyUser> users);

    XhyUser getByIdWithMemberInfo(Long userId);

    Map<Long, XhyUser> getByIdsWithMemberInfo(List<Long> userIds);

    Map<Long, XhyUser> getByIds(List<Long> userIds);

    Map<Long, XhyUser> getByIds(List<Long> userIds, Integer shId);

    List<XhyUser> getListByMobiles(Integer shId, List<String> mobiles, Boolean withMemberInfo);

    List<XhyUser> getListByMobilesWithMemberInfo(Integer shId, List<String> mobiles);

    XhyUser getOneByMobile(Integer shId, String mobile);

    XhyUser getOneByEmail(Integer shId, String email);

    List<XhyUser> getListByKeyword(Integer shId, String keyword);

    List<XhyUser> searchUserWithJobName(Integer shId, Integer type, String searchText, Integer limit);

    Map<String, XhyUser> getExistMobileMapWithMember(Integer shId, Integer branchId, List<String> mobiles);

    List<ReceiptSendUserVO> getSendUserInfos(Integer shId, List<Long> userIds);

    List<UserManageVo> getCompanyListForSelect(Integer shId, String keyword);

    List<Map<String, Object>> statUserDataList(Integer shId, Date startDate, Date endDate);

    void companyRegister(CompanyRegisterDto dto);

    void changeCompanyAdmin(Integer shId, Long companyId, Long userId);

    Map<Long, Object> bringFieldAnswersByMobileOnly(Integer shId, Long formId, String mobile);

    Map<Long, Object> bringFieldAnswersByMobile(Integer shId, Long userId, Long formId, String mobile, String signUpMode);

    Map<Long, Object> bringFieldAnswers(Integer shId, Long userId, Long formId, String mobile, Long companyId, Long memberId);

    UserCardInfoVo getUserCardInfo(Integer shId, Long userId);

    XhyCompany checkIsCompanyAdmin(Long userId);

    /**
     * 按目标单位校验单位管理员，避免多单位用户因单值选择而误判。
     */
    XhyCompany checkIsCompanyAdmin(Long userId, Integer shId, Long companyId);

    List<Long> getCompanyContactUser(Integer shId, Long companyId);

    XhyUser getOneByIdCardWithMemberInfo(Integer shId, String idCard);

    void buildCompanyIdentity(List<UserManageVo> companyList, Integer shId);

    void mergeUserAndMemberPoolAnswers(Integer shId, List<XhyFormField> fields, Long userId, Long memberId, Map<Long, Object> result);

    void deletePersonInfo(Long userId, Integer shId, String mobile);

    List<Long> getMemberIdsByKeyword(Integer shId, String keyword, String field, Integer userType, boolean searchCompany, Integer memberType);

    List<Long> getMemberIdsByJobIds(Integer shId, List<Integer> jobIds, Integer memberType);

    Map<String, Object> getUserListForNotice(ReceiptUserListQueryDto query);

    ReceiptNoticeMemberFilterDto resolveNoticeMemberFilter(ReceiptUserListQueryDto query);

    Map<String, Object> buildActivityMemberNoticeList(ActivityMemberNoticeQueryDto query, ReceiptNoticeMemberFilterDto filter,
                                                      Map<Long, Long> registeredUserMap);

    void checkListCover(Integer shId, List<ReceiptSendUserVO> userList);

    boolean getIsMemberByMobileOrCompanyName(Integer shId, String mobile, String companyName);

    void disposeJobName(Integer shId, List<? extends DisposeJobName> list);

    void disposeJobName(Integer shId, List<? extends DisposeJobName> list, boolean preferDelegate);

    Map<Long, List<XhyMember>> getMemberInfoByUserIds(List<Long> userIds);

    List<XhyUser> getByMemberIdAndUserType(Long memberId, Integer userType);

    /**
     * 按会员 id + 租户取代表人和联系人；管理端使用，避免按 memberId 读到其他协会数据。
     */
    List<XhyUser> getByMemberIdAndUserType(Long memberId, Integer userType, Integer shId);

    /**
     * 小程序单位会员人员列表：代表人/联络人 + 已认证单位员工（userType=4，与代表人/联络人去重）。
     * userType=4 时仅返回已认证单位员工；userType 为其他值时保持原过滤逻辑不追加员工。
     */
    List<XhyUser> getByMemberIdWithCompanyEmployee(Integer shId, Long memberId, Integer userType);

    List<XhyUser> getByMemberIds(List<Long> memberIds, Integer userType);

    List<XhyUser> getByMemberIds(List<Long> memberIds);
    /**
     * 构造个人用户身份信息
     *
     * @param personList    用户信息list
     * @param shId          协会id
     * @param needOfferInfo
     */
    void buildPersonalIdentity(List<UserManageVo> personList, Integer shId, boolean needOfferInfo);

    Long getMemberIdByUserId(Long userId);

    List<XhyMember> getMemberInfoByUserId(Long userId, Integer memberType);

    void setContactTagName(Integer shId, List<XhyUser> users);

    /**
     * 会费到期类自动通知接收人查询。
     *
     * @param userType 与消息配置 sendTo 一致：1 代表人、3 联络人；0 表示单位会员代表人与联络人均通知
     */
    List<UserSmsSendVO> getMemberShipNoticeUserIds(Integer shId, String formatDate, Integer userType);

    List<Long> getAllMemberUserIds(Integer shId);

    /**
     * 协会「会员人员」口径下 userId → 代表性会籍 id：
     * 优先取本人/代表人直连会籍，无直连会籍时取联络人会籍，同一层多会籍取最小 memberId。
     */
    Map<Long, Long> getMemberRepresentativeMemberIdMap(Integer shId);

    void deleteByMemberId(Integer shId, Long memberId);

    void recoverMemberUser(Long memberId, String userIds);

    List<UserVo> getConcatUsers(Integer shId, List<Long> memberIds);

    List<UserVo> getPrimaryUsers(Integer shId, List<Long> memberIds);

    void batchDeleteUserMember(List<Long> memberIds);

    void add(UserFormDto contact);

    void updateContactTag(Integer shId, Long memberId, Long userId, Integer tagId);

    void deleteByMemberIdAndUserId(List<Long> userId, Long memberId);

    void batchUpdateMemberUser(List<XhyMemberUser> updateContact);

    List<Long> getUserIdsByAdminId(Integer shId, Long adminId);

    Map<String, Object> getPersonList(UserSearchBo userSearchBo);

    Map<String, Object> getCompanyList(Integer shId, String keyword, Long companyId, Integer page, Integer size, String fieldValue);

    void deleteCompanyInfo(Long companyId, Integer shId);

    void disposeJobNameForWxUserInfo(XhyUser user);

    String exportPersonList(UserSearchBo userSearchBo, Long taskId);

    String exportCompanyList(CompanyExportDto companyExportDto);

    List<CertOwnerVo> getCertOwnerList(Integer shId, String keyword, Integer certType);

    Map<String, Object> loginByEmailCode(LoginByEmailDto loginByEmailDto);

    Map<String, Object> submitUserInfo(LoginByEmailDto loginByEmailDto);

    Map<String, Object> userClaim(Integer shId, String wxOpenid, XhyUser user);

    Map<String, Object> loginByEmail(Integer shId, String mobile, String email, String code, String openId);

    XhyCompany checkCompanyEmployeeOperateAuth(XhyPrincipal principal, Long targetUserId, boolean allowCreate);

}
