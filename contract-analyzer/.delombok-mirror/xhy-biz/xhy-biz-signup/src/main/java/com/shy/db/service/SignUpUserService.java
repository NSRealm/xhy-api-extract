package com.shy.db.service;

import com.shy.common.dto.MemberSignUpStatDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.export.ActivityCompanyStatExportDto;
import com.shy.common.dto.export.ActivityMemberExportDto;
import com.shy.db.bo.*;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.vo.*;
import com.shy.db.spi.order.ShipAddressCmd;
import com.shy.common.bo.TkPayNotifyBo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author lxl
 * @Description
 * @createTime 2023年02月06日 10:35:00
 */
public interface SignUpUserService {

    void deleteBySubjectIdAndType(Integer shId, Long subjectId);

    List<XhyCheckRecord> checkRecord(Long signUserId, Integer shId, Integer checkType);

    void batchInsert(List<XhySignUpUser> userList);

    List<XhySignUpUser> getActivityUserList(SignUpSearchBo searchBo);

    int getRegistrationNum(Integer shId, Long suId);

    int getRegistrationCompanyNum(Integer shId, Long suId);

    int getCheckCount(Integer shId, Long suId, Boolean isMember);

    int getCheckOutCount(Integer shId, Long suId, Boolean isMember);

    int getCancelUserCount(Integer shId, Long suId);

    List<ActivityUserVo> getCheckUserList(Integer shId, Long suId, Date checkTime);

    Integer updateById(XhySignUpUser signUpUser);

    int logicDeleteById(Long id);

    void validUserMobile(XhySignUpUser signUpUser, int type);

    List<Long> selectCheckUserIdList(Integer shId, Long suId, boolean isMember);

    List<ZpActivityUserListForReport> getUserListForReport(SignUpSearchBo searchBo);

    XhySignUpUser getEffectiveUser(Integer shId, Long suId, Long userId);

    List<XhySignUpUser> getByIds(List<Long> ids);

    XhySignUpUser getById(Long id);

    int getIncrease(Long suId, Date lastTime);

    Map<Long, Long> getRegisteredUserIds(Integer shId, Long suId);

    Map<Long, Long> getRegisteredUserByIsMember(Integer shId, Long suId, Boolean isMember, Long tagId, Integer status, String activityKeyword, Long agendaId);

    List<XhySignUpUser> getAgentList(Long suId, Long userId);

    List<XhySignUpUser> getRegisteredList(Integer shId, Long suId);

    /**
     * 根据商会id 活动报名信息id 分组id查询已报名用户
     *
     * @param shId    商会id
     * @param suId    报名信息id
     * @param groupId 分组id
     */
    List<XhySignUpUser> getRegisteredList(Integer shId, Long suId, Long groupId);

    void batchUpdate(List<XhySignUpUser> needUpdates);

    List<XhySignUpUser> getListByRequestId(Long requestId);

    XhySignUpUser getByScanCode(String scanCode);

    Map<String, Object> getUserListToNotice(ActivitySignUpNoticeQueryDto query);

    void updateRegisterStatusByIds(List<Long> ids, Integer registerStatus);

    void deleteByIds(List<Long> ids, Long optUserId);

    Map<String, Object> getGivenList(Integer shId, Long suId, Integer page, Integer size, Integer buyType, String keyword, Integer type);

    XhySignUpUser getRegisterBySuIdAndUserId(Long userId, Long suId);

    boolean getRegisteredUserExist(Integer shId, Long suId);

    void auditRequest(Long requestId, Integer auditStatus, String note, Long optUserId);

    XhySignUpUser getByIdAndShId(Long signUserId, Integer shId);

    RegistrationItem getRegistrationItem(Long requestId, Integer pageNum, Integer pageSize);

    RegistrationItem getSignUpDetailByDisCodeId(Long codeId, Integer pageNum, Integer pageSize);

    void setMemberInfo(List<XhySignUpUser> list);

    void deleteSignRequest(Long requestId);

    void batchSignUpByAdmin(SignUpByAdminVo signUpByAdminVo);

    List<RegistrationItem> getMyRegistration(Long userId, Long subjectId, Integer type);

    Integer draw(Long signUserId, Long requestUser);

    int getDrawCount(Integer shId, Long suId);

    List<XhySignUpUser> getWxConsoleUsers(Integer shId, Long suId, Integer registerStatus, Integer checkStatus, String keyword);

    void signUpCancel(XhySignUpRequest signUpRequest, Long optUserId);

    List<Long> givenTicket(Long suId, List<MultiFeeDto> fees, List<Long> userIds, Integer codeNum, String remark);

    List<Long> batchGivenTicket(Long suId, List<MultiFeeDto> fees, List<ActivityTicketGivenBo> jobIds, String remark);

    Map<String, Object> getSignUsersByCompanyName(Long suId, String companyName, Integer page, Integer size);

    Map<String, Object> getAgendaUsers(Long suId, Long agendaId, Long groupId, Integer page, Integer size, String sortBy);

    void deleteUser(Long signUserId, Long optUserId);

    List<ActivityTagSort> getExistTags(Integer shId, Long suId);

    void sortByTag(Long suId, Long tagId, Integer minSort);

    void updateSort(Long signUserId, Integer sortOrder);

    String getSignUpImportExcel(Integer shId, Long suId);

    List<SignUpUserImportVo> importSignUpInfo(Integer shId, Long subjectId, Integer subjectType, MultipartFile file) throws IOException;

    XhySignUpUser searchByUsernameAndMobile(String username, String mobile, Integer shId, Long subjectId);

    XhySignUpUser searchOwnedByUsernameAndMobile(String username, String mobile, Integer shId, Long subjectId, Long userId);

    Map<Long, String> getSignUserFeeNameBySignUserIds(List<Long> signUserIds);

    Map<Long, SignUserFeeNameDto> getSignUserFeeDtoBySignUserIds(List<Long> signUserIds);

    /**
     * 批量发证前填充报名套餐相关证书字段（套餐名/学时/学分/套餐课程等）
     */
    void fillPackageFieldAnswersForCert(Integer certId, List<BatchCreateCertBo> certBoList);

    /**
     * 独立考试、培训课程考试发证前回填考试完成时间、考试分数。
     */
    void fillExamResultFieldsForCert(Integer shId, Integer certId, List<BatchCreateCertBo> certBoList);

    void fillSignUpSnapshotFieldsForCert(List<BatchCreateCertBo> certBoList);

    List<SignUserFeeDto> getFeeListBySignUserId(Integer shId, Long signUserId);

    /**
     * 恢复报名相关数据
     */
    void signUpRecover(Integer pyId);

    void applyCert(ShipAddressCmd shipAddress, Long userId);

    /**
     * 获取已经报名的人数<p>
     * 报名人数的选择有如下规则：<p>
     * 报名交钱了就占名额，免费的按审核通过占名额
     * @return 报名信息表和报名人数的映射map
     */
    Map<Long, Integer> getRegisterAlreadyNum(Integer shId, List<Long> suIds);

    List<SignUserFeeDto> getFeeListBySignUserIds(Integer shId, List<Long> suIds);

    /**
     * 获取打印活动流程单所需数据
     *
     * @param sIds       XhySignUpUser---Id
     * @param needMobile 是否需要手机号
     * @param fieldIds 需要携带的报名表单字段
     * @return 流程单数据
     */
    ActivityPrintDto getActivityPrintInfo(List<Long> sIds, Boolean needMobile, List<Long> fieldIds, Integer shId);

    /**
     * 从报名表单答案回填人员姓名/手机/单位等展示字段（含 fieldAnswers）。
     * 只取报名表单，表单无字段或无答案则为空，不用用户表/用户池兜底。
     *
     * @param shId   协会 id
     * @param formId 报名表单 id
     * @param users  报名人员列表
     */
    void fillPersonalInfoFromSignForm(Integer shId, Long formId, List<XhySignUpUser> users);

    /**
     * 列表展示：从报名表单回填姓名/手机/单位等，并清空 fieldAnswers。
     */
    void fillPersonalInfoFromSignFormForList(Integer shId, Long formId, List<XhySignUpUser> users);

    /**
     * 获取报名表单可打印字段
     * @param suId
     * @return
     */
    List<XhyFormField> getPrintFields(Long suId, Integer shId);

    void importAdminRemark(Integer shId, Long suId, MultipartFile file) throws IOException;

    List<XhySignUpUser> findByUserIds(Integer shId, Long suId, List<Long> userIds);

    List<XhySignUpUser> findByUserIdAndSuIds(Integer shId, Long userId, List<Long> suIds);

    List<ReceiptSendUserVO> getResourceUsersToNotice(Integer shId, Integer resourceId, Integer activityId);

    List<Long> getUserIdsByResourceId(Integer shId, Integer activityId, Integer resourceId);

    void updateBuyNum(Integer shId, Long requestId, Integer buyNum);

    int getCheckCompanyCount(Integer shId, Long suId);

    void setFeeInfo(List<XhySignUpUser> list);

    List<XhySignUpUser> getOrderDetail(Long requestId, Integer shId);

    String exportSignUpMember(ActivityMemberExportDto activityMemberExportDto);

    /**
     * 批量发证
     *
     * @param shId        协会id
     * @param subjectId
     * @param signUserIds
     * @param signType    报名类型
     * @return
     */
    Map<String, Object> batchCreateCert(Integer shId, Long subjectId, List<Long> signUserIds, Integer signType, Long examinationId);

    List<MemberLatestUpdateVo> getUserLatestUpdate(Integer shId, Long userId);

    Integer statSignUpData(Integer shId, String startDate, String endDate);

    List<Map<String, Object>> statSignUpDataList(Integer shId, Date startDate, Date endDate);

    Map<Long, Integer> getActivityRegisterSuccessCount(int shId, List<Long> suIds);

    BigDecimal getSignUpFee(Long requestId);

    /**
     * 根据改价金额 重新计算报名人员的费用
     */
    void changeSignUpUserFee(Long requestId, BigDecimal changeFee);

    XhySignUpRequest signUpCommit(SignUpCommitDto signUpCommit, Long userId, Long memberId);

    void updateRegisterStatusByRequestId(Long requestId, int registrationStatus);

    List<XhySignRequestFee> signUpFeeDetail(Long requestId);

    XhySignUpUser getUserLastSignUp(Integer shId, Long suId, Long userId);

    void updateExpireTime(Long signUserId, Date expireTime);

    SignUpUserDetailVo getSignUpUserList(Long requestId);

    SignUpRequestInfoVo getSignUpInfoByRequestId(Integer shId, Long requestId);

    void changeSignUser(XhySignUpUser signUpUser);

    void updateLastCheckTime(Long id, Date checkTime);

    Map<Long, List<XhyCheckRecord>> getCheckRecordBySignUserIds(List<Long> signUserIds);

    /**
     * 查询存在签到记录（签到/签退/打卡任一）的报名人 id 集合，供列表判断是否展示历史记录入口。
     */
    Set<Long> getHasCheckRecordSignUserIds(List<Long> signUserIds);

    void addCheckRecord(XhySignUpUser signUpUser, int checkType);

    /**
     * 新增打卡记录（type=3，可重复），返回打卡时间。
     */
    Date addCheckInRecord(XhySignUpUser signUpUser);

    void batchInsertCheckRecord(List<XhySignUpUser> signUpUsers);

    boolean signUpCancel(List<XhySignUpUser> signUpUsers, XhySignUpRequest request, boolean isPart);

    /**
     * 单位会员报名统计/未报名名单（拆分查询，分页在实现内处理；调用方不要再 startPage）
     */
    List<CompanyMembersBo> getCompanyMembers(Integer shId, Long suId, Integer jobId, Integer registrationStatus, Integer branchId,
                                             Integer page, Integer limit);

    /**
     * 参会者列表「单位视图」：按 company_id 聚合的报名单位分页数据（分页在实现内处理，调用方不要再 startPage）
     */
    List<CompanySignStatBo> getCompanySignStat(Integer shId, Long suId, String keyword, Integer jobId,
                                               Integer page, Integer limit);

    /**
     * 参会者列表「单位视图」：批量取当页单位下的报名人员（含报名票种），随单位列表一次返回
     */
    List<XhySignUpUser> getCompanySignUsers(Integer shId, Long suId, List<Long> companyIds);

    /**
     * 参会者列表「单位视图」导出（与列表同源同筛选，不分页）
     */
    String exportCompanySignStat(ActivityCompanyStatExportDto exportDto);

    /**
     * 后台调整单位参会代表（投票人）：同单位互斥 + 写报名修改日志，单事务
     *
     * @return 被替换/被取消的原代表姓名，未发生替换时返回 null
     */
    String updateCompanyDelegateSignUp(Integer shId, Long suId, Long companyId, Long signUpUserId,
                                       Boolean delegate, String opName);

    List<Long> getActUserByChannelSource(Integer shId, Long suId, String channelSource);

    Boolean getCompanyDelegated(Integer shId, Long suId, Long companyId);

    void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean userEdit);

    Map<String,Object> getModifyLogs(Integer shId, Long suId, String username, Integer page, Integer size);

    void addToCertAward(XhySignUpInfo signUpInfo, XhySignUpUser signUpUser);

    /**
     * 统计会员报名记录
     * @return
     */
    List<MemberSignUpStatDto> memberSignUpStat(Integer shId, Integer type, Date startTime, Date endTime);

    CertWithFields permitListWithSignInfo(Integer certId, Long signUserId, Integer shId);

    Map<String, Object> getList4Mina(Integer shId, Long activityId, Integer page, Integer limit);

    void updateReminder(List<Long> id, String reminder, Integer shId);

    void updateAdminNote(List<Long> id, String note);

    /**
     * 根据suIds获取报名成功的有效记录
     */
    Map<Long, List<XhySignUpUser>> findSignUpSucUserBySuIds(Integer shId, List<Long> suIds);

    void cancelRegistration(Long id, Long userId);

    void cancelRegistrationAll(Long requestId, Long userId);

    /**
     * 创建单位预报名人员（status=-1 待审核，request_id 为空，由 request_pre 关联）
     */
    Long createCompanyPreUser(XhySignUpUser signUpUser, List<MultiFeeDto> multiFees, Long companyId,
                              Long operatorUserId, Long operatorMemberId, int source, boolean mmsSelfService);

    /**
     * 单位管理员修改待报名池中的预报名人员（表单、票种）
     */
    void updateCompanyPreUser(Long signUserId, XhySignUpUser signUpUser, List<MultiFeeDto> multiFees,
                              Long operatorUserId, Long operatorMemberId, boolean mmsSelfService);

    /**
     * 单位预报名转正式前按整批最终报名人重放正式报名准入。
     */
    void validCompanyPreFinalize(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, boolean isLive,
                                 boolean mmsSelfService);

    /**
     * 回填活动报名人员的环节信息，供预报名编辑回显
     */
    void fillAgendaIdsForActivitySignUp(Integer shId, Long activityId, List<XhySignUpUser> signUpUsers);

    /**
     * 单位分批提交：将预报名人员纳入正式 request
     */
    void finalizeCompanyPreUsers(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers,
                                 XhySignUpRequest request, Long adminUserId, boolean isLive,
                                 boolean mmsSelfService);

    Map<String, Object> getActivityMemberListForNotice(ActivityMemberNoticeQueryDto query);


}
