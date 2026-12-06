package com.shy.db.service.impl;

import com.shy.common.dto.MemberSignUpStatDto;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.export.ActivityCompanyStatExportDto;
import com.shy.common.dto.export.ActivityMemberExportDto;
import com.shy.db.bo.*;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.spi.order.ShipAddressCmd;
import com.shy.db.spi.signup.VoteSignUpCheckSpi;
import com.shy.db.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 报名用户门面/兼容层：对外方法签名不变，内部按职责转发到各子服务（basic/tag/notice/cert/form/delegate/fee/registration）。
 * 报名主流程、查询统计、签到、费用等已拆分到对应子服务，本类仅保留轻量查询与委托转发。
 *
 * @author lxl
 * @createTime 2023年02月06日 16:23:00
 */
@Service
public class SignUpUserServiceImpl implements SignUpUserService, VoteSignUpCheckSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpUserServiceImpl.class);
    @Autowired
    private SignUpNoticeService signUpNoticeService;
    @Autowired
    private SignUpTagService signUpTagService;
    @Autowired
    private SignUpDelegateService signUpDelegateService;
    @Autowired
    private SignUpCertService signUpCertService;
    @Autowired
    private SignUpFormService signUpFormService;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpRegistrationService signUpRegistrationService;
    @Autowired
    private SignUpCheckService signUpCheckService;
    @Resource
    private SignUpFeeService signUpFeeService;

    // ===================== 签到委托（SignUpCheckService） =====================
    @Override
    public List<XhyCheckRecord> checkRecord(Long signUserId, Integer shId, Integer checkType) {
        return signUpCheckService.checkRecord(signUserId, shId, checkType);
    }

    @Override
    public int getCheckCount(Integer shId, Long suId, Boolean isMember) {
        return signUpCheckService.getCheckCount(shId, suId, isMember);
    }

    @Override
    public int getCheckOutCount(Integer shId, Long suId, Boolean isMember) {
        return signUpCheckService.getCheckOutCount(shId, suId, isMember);
    }

    @Override
    public List<ActivityUserVo> getCheckUserList(Integer shId, Long suId, Date checkTime) {
        return signUpCheckService.getCheckUserList(shId, suId, checkTime);
    }

    @Override
    public List<Long> selectCheckUserIdList(Integer shId, Long suId, boolean isMember) {
        return signUpCheckService.selectCheckUserIdList(shId, suId, isMember);
    }

    @Override
    public int getCheckCompanyCount(Integer shId, Long suId) {
        return signUpCheckService.getCheckCompanyCount(shId, suId);
    }

    @Override
    public void updateLastCheckTime(Long id, Date checkTime) {
        signUpCheckService.updateLastCheckTime(id, checkTime);
    }

    @Override
    public Map<Long, List<XhyCheckRecord>> getCheckRecordBySignUserIds(List<Long> signUserIds) {
        return signUpCheckService.getCheckRecordBySignUserIds(signUserIds);
    }

    @Override
    public Set<Long> getHasCheckRecordSignUserIds(List<Long> signUserIds) {
        return signUpCheckService.getHasCheckRecordSignUserIds(signUserIds);
    }

    @Override
    public void addCheckRecord(XhySignUpUser signUpUser, int checkType) {
        signUpCheckService.addCheckRecord(signUpUser, checkType);
    }

    @Override
    public Date addCheckInRecord(XhySignUpUser signUpUser) {
        return signUpCheckService.addCheckInRecord(signUpUser);
    }

    @Override
    public void batchInsertCheckRecord(List<XhySignUpUser> signUpUsers) {
        signUpCheckService.batchInsertCheckRecord(signUpUsers);
    }

    // ===================== 基础读写（叶子）委托 =====================
    @Override
    public Integer updateById(XhySignUpUser signUpUser) {
        return signUpUserBasicService.updateById(signUpUser);
    }

    @Override
    public int logicDeleteById(Long id) {
        return signUpUserBasicService.logicDeleteById(id);
    }

    @Override
    public XhySignUpUser getEffectiveUser(Integer shId, Long suId, Long userId) {
        return signUpUserBasicService.getEffectiveUser(shId, suId, userId);
    }

    @Override
    public List<XhySignUpUser> getByIds(List<Long> ids) {
        return signUpUserBasicService.getByIds(ids);
    }

    @Override
    public XhySignUpUser getById(Long id) {
        return signUpUserBasicService.getById(id);
    }

    @Override
    public XhySignUpUser getByIdAndShId(Long signUserId, Integer shId) {
        return signUpUserBasicService.getByIdAndShId(signUserId, shId);
    }

    @Override
    public void batchUpdate(List<XhySignUpUser> needUpdates) {
        signUpUserBasicService.batchUpdate(needUpdates);
    }

    @Override
    public Map<Long, Long> getRegisteredUserByIsMember(Integer shId, Long suId, Boolean isMember, Long tagId, Integer status, String activityKeyword, Long agendaId) {
        return signUpUserBasicService.getRegisteredUserByIsMember(shId, suId, isMember, tagId, status, activityKeyword, agendaId);
    }

    @Override
    public XhySignUpUser getUserLastSignUp(Integer shId, Long suId, Long userId) {
        return signUpUserBasicService.getUserLastSignUp(shId, suId, userId);
    }

    @Override
    public List<XhySignUpUser> findByUserIds(Integer shId, Long suId, List<Long> userIds) {
        return signUpUserBasicService.findByUserIds(shId, suId, userIds);
    }

    // ===================== 基础写入 / 轻量查询 / 叶子更新委托（Basic） =====================
    @Override
    public void deleteBySubjectIdAndType(Integer shId, Long subjectId) {
        signUpUserBasicService.deleteBySubjectIdAndType(shId, subjectId);
    }

    @Override
    public void batchInsert(List<XhySignUpUser> userList) {
        signUpUserBasicService.batchInsert(userList);
    }

    @Override
    public XhySignUpUser getByScanCode(String scanCode) {
        return signUpUserBasicService.getByScanCode(scanCode);
    }

    @Override
    public XhySignUpUser getRegisterBySuIdAndUserId(Long userId, Long suId) {
        return signUpUserBasicService.getRegisterBySuIdAndUserId(userId, suId);
    }

    @Override
    public boolean getRegisteredUserExist(Integer shId, Long suId) {
        return signUpUserBasicService.getRegisteredUserExist(shId, suId);
    }

    @Override
    public XhySignUpUser searchByUsernameAndMobile(String username, String mobile, Integer shId, Long subjectId) {
        return signUpUserBasicService.searchByUsernameAndMobile(username, mobile, shId, subjectId);
    }

    @Override
    public XhySignUpUser searchOwnedByUsernameAndMobile(String username, String mobile, Integer shId, Long subjectId, Long userId) {
        return signUpUserBasicService.searchOwnedByUsernameAndMobile(username, mobile, shId, subjectId, userId);
    }

    @Override
    public List<XhySignUpUser> findByUserIdAndSuIds(Integer shId, Long userId, List<Long> suIds) {
        return signUpUserBasicService.findByUserIdAndSuIds(shId, userId, suIds);
    }

    @Override
    public void updateExpireTime(Long signUserId, Date expireTime) {
        signUpUserBasicService.updateExpireTime(signUserId, expireTime);
    }

    @Override
    public void updateReminder(List<Long> id, String reminder, Integer shId) {
        if (shId != null && id != null && !id.isEmpty()) {
            for (Long userId : id) {
                if (getByIdAndShId(userId, shId) == null) {
                    throw new ValidateException("报名信息不存在！");
                }
            }
        }
        signUpUserBasicService.updateReminder(id, reminder);
    }

    @Override
    public void updateAdminNote(List<Long> id, String note) {
        signUpUserBasicService.updateAdminNote(id, note);
    }

    // ===================== 查询 / 统计 / 报表委托（Basic） =====================
    @Override
    public List<XhySignUpUser> getActivityUserList(SignUpSearchBo searchBo) {
        return signUpUserBasicService.getActivityUserList(searchBo);
    }

    @Override
    public int getRegistrationNum(Integer shId, Long suId) {
        return signUpUserBasicService.getRegistrationNum(shId, suId);
    }

    @Override
    public int getRegistrationCompanyNum(Integer shId, Long suId) {
        return signUpUserBasicService.getRegistrationCompanyNum(shId, suId);
    }

    @Override
    public int getCancelUserCount(Integer shId, Long suId) {
        return signUpUserBasicService.getCancelUserCount(shId, suId);
    }

    @Override
    public Map<Long, Long> getRegisteredUserIds(Integer shId, Long suId) {
        return signUpUserBasicService.getRegisteredUserIds(shId, suId);
    }

    @Override
    public List<XhySignUpUser> getRegisteredList(Integer shId, Long suId) {
        return signUpUserBasicService.getRegisteredList(shId, suId);
    }

    @Override
    public List<XhySignUpUser> getRegisteredList(Integer shId, Long suId, Long groupId) {
        return signUpUserBasicService.getRegisteredList(shId, suId, groupId);
    }

    @Override
    public List<XhySignUpUser> getAgentList(Long suId, Long userId) {
        return signUpUserBasicService.getAgentList(suId, userId);
    }

    @Override
    public int getIncrease(Long suId, Date lastTime) {
        return signUpUserBasicService.getIncrease(suId, lastTime);
    }

    @Override
    public Map<Long, Integer> getRegisterAlreadyNum(Integer shId, List<Long> suIds) {
        return signUpUserBasicService.getRegisterAlreadyNum(shId, suIds);
    }

    @Override
    public List<ZpActivityUserListForReport> getUserListForReport(SignUpSearchBo searchBo) {
        return signUpUserBasicService.getUserListForReport(searchBo);
    }

    @Override
    public Map<Long, Integer> getActivityRegisterSuccessCount(int shId, List<Long> suIds) {
        return signUpUserBasicService.getActivityRegisterSuccessCount(shId, suIds);
    }

    @Override
    public List<CompanyMembersBo> getCompanyMembers(Integer shId, Long suId, Integer jobId, Integer registrationStatus, Integer branchId, Integer page, Integer limit) {
        return signUpUserBasicService.getCompanyMembers(shId, suId, jobId, registrationStatus, branchId, page, limit);
    }

    @Override
    public List<CompanySignStatBo> getCompanySignStat(Integer shId, Long suId, String keyword, Integer jobId, Integer page, Integer limit) {
        return signUpUserBasicService.getCompanySignStat(shId, suId, keyword, jobId, page, limit);
    }

    @Override
    public List<XhySignUpUser> getCompanySignUsers(Integer shId, Long suId, List<Long> companyIds) {
        return signUpUserBasicService.getCompanySignUsers(shId, suId, companyIds);
    }

    @Override
    public String exportCompanySignStat(ActivityCompanyStatExportDto exportDto) {
        return signUpUserBasicService.exportCompanySignStat(exportDto);
    }

    @Override
    public String updateCompanyDelegateSignUp(Integer shId, Long suId, Long companyId, Long signUpUserId, Boolean delegate, String opName) {
        return signUpUserBasicService.updateCompanyDelegateSignUp(shId, suId, companyId, signUpUserId, delegate, opName);
    }

    @Override
    public List<Long> getActUserByChannelSource(Integer shId, Long suId, String channelSource) {
        return signUpUserBasicService.getActUserByChannelSource(shId, suId, channelSource);
    }

    @Override
    public Map<Long, List<XhySignUpUser>> findSignUpSucUserBySuIds(Integer shId, List<Long> suIds) {
        return signUpUserBasicService.findSignUpSucUserBySuIds(shId, suIds);
    }

    @Override
    public Map<String, Object> getSignUsersByCompanyName(Long suId, String companyName, Integer page, Integer size) {
        return signUpUserBasicService.getSignUsersByCompanyName(suId, companyName, page, size);
    }

    @Override
    public Map<String, Object> getAgendaUsers(Long suId, Long agendaId, Long groupId, Integer page, Integer size, String sortBy) {
        return signUpUserBasicService.getAgendaUsers(suId, agendaId, groupId, page, size, sortBy);
    }

    @Override
    public Map<String, Object> getModifyLogs(Integer shId, Long suId, String username, Integer page, Integer size) {
        return signUpUserBasicService.getModifyLogs(shId, suId, username, page, size);
    }

    @Override
    public List<MemberLatestUpdateVo> getUserLatestUpdate(Integer shId, Long userId) {
        return signUpUserBasicService.getUserLatestUpdate(shId, userId);
    }

    @Override
    public List<MemberSignUpStatDto> memberSignUpStat(Integer shId, Integer type, Date startTime, Date endTime) {
        return signUpUserBasicService.memberSignUpStat(shId, type, startTime, endTime);
    }

    @Override
    public Integer statSignUpData(Integer shId, String startDate, String endDate) {
        return signUpUserBasicService.statSignUpData(shId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> statSignUpDataList(Integer shId, Date startDate, Date endDate) {
        return signUpUserBasicService.statSignUpDataList(shId, startDate, endDate);
    }

    @Override
    public String exportSignUpMember(ActivityMemberExportDto activityMemberExportDto) {
        return signUpUserBasicService.exportSignUpMember(activityMemberExportDto);
    }

    @Override
    public Map<String, Object> getList4Mina(Integer shId, Long activityId, Integer page, Integer limit) {
        Map<String, Object> map = signUpUserBasicService.getList4Mina(shId, activityId, page, limit);
        if (map == null || map.get("list") == null) {
            return map;
        }
        @SuppressWarnings("unchecked")
        List<XhySignUpUser> list = (List<XhySignUpUser>) map.get("list");
        if (list.isEmpty()) {
            return map;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId);
        Long formId = signUpInfo == null ? null : signUpInfo.getFormId();
        signUpFormService.fillPersonalInfoFromSignFormForList(shId, formId, list);
        return map;
    }

    // ===================== 标签委托 =====================
    @Override
    public List<ActivityTagSort> getExistTags(Integer shId, Long suId) {
        return signUpTagService.getExistTags(shId, suId);
    }

    @Override
    public void sortByTag(Long suId, Long tagId, Integer minSort) {
        signUpTagService.sortByTag(suId, tagId, minSort);
    }

    @Override
    public void updateSort(Long signUserId, Integer sortOrder) {
        signUpTagService.updateSort(signUserId, sortOrder);
    }

    // ===================== 通知委托 =====================
    @Override
    public Map<String, Object> getUserListToNotice(ActivitySignUpNoticeQueryDto query) {
        return signUpNoticeService.getUserListToNotice(query);
    }

    @Override
    public List<ReceiptSendUserVO> getResourceUsersToNotice(Integer shId, Integer resourceId, Integer activityId) {
        return signUpNoticeService.getResourceUsersToNotice(shId, resourceId, activityId);
    }

    @Override
    public List<Long> getUserIdsByResourceId(Integer shId, Integer activityId, Integer resourceId) {
        return signUpNoticeService.getUserIdsByResourceId(shId, activityId, resourceId);
    }

    @Override
    public Map<String, Object> getActivityMemberListForNotice(ActivityMemberNoticeQueryDto query) {
        return signUpNoticeService.getActivityMemberListForNotice(query);
    }

    // ===================== 费用委托 =====================
    @Override
    public Map<Long, String> getSignUserFeeNameBySignUserIds(List<Long> signUserIds) {
        return signUpFeeService.getSignUserFeeNameBySignUserIds(signUserIds);
    }

    @Override
    public Map<Long, SignUserFeeNameDto> getSignUserFeeDtoBySignUserIds(List<Long> signUserIds) {
        return signUpFeeService.getSignUserFeeDtoBySignUserIds(signUserIds);
    }

    @Override
    public List<SignUserFeeDto> getFeeListBySignUserId(Integer shId, Long signUserId) {
        return signUpFeeService.getFeeListBySignUserId(shId, signUserId);
    }

    @Override
    public List<SignUserFeeDto> getFeeListBySignUserIds(Integer shId, List<Long> suIds) {
        return signUpFeeService.getFeeListBySignUserIds(shId, suIds);
    }

    @Override
    public void setFeeInfo(List<XhySignUpUser> list) {
        signUpFeeService.setFeeInfo(list);
    }

    @Override
    public BigDecimal getSignUpFee(Long requestId) {
        return signUpFeeService.getSignUpFee(requestId);
    }

    /**
     * 根据改价金额 重新计算报名人员的费用
     */
    @Override
    public void changeSignUpUserFee(Long requestId, BigDecimal changeFee) {
        signUpFeeService.changeSignUpUserFee(requestId, changeFee);
    }

    @Override
    public List<XhySignRequestFee> signUpFeeDetail(Long requestId) {
        return signUpFeeService.signUpFeeDetail(requestId);
    }

    // ===================== 表单委托 =====================
    @Override
    public ActivityPrintDto getActivityPrintInfo(List<Long> sIds, Boolean needMobile, List<Long> fieldIds, Integer shId) {
        if (shId != null && sIds != null && !sIds.isEmpty()) {
            for (Long sId : sIds) {
                if (getByIdAndShId(sId, shId) == null) {
                    throw new ValidateException("报名信息不存在！");
                }
            }
        }
        return signUpFormService.getActivityPrintInfo(sIds, needMobile, fieldIds);
    }

    @Override
    public void fillPersonalInfoFromSignForm(Integer shId, Long formId, List<XhySignUpUser> users) {
        signUpFormService.fillPersonalInfoFromSignForm(shId, formId, users);
    }

    @Override
    public void fillPersonalInfoFromSignFormForList(Integer shId, Long formId, List<XhySignUpUser> users) {
        signUpFormService.fillPersonalInfoFromSignFormForList(shId, formId, users);
    }

    @Override
    public List<XhyFormField> getPrintFields(Long suId, Integer shId) {
        if (shId != null && signUpInfoService.getSignUpInfoByIdAndShId(suId, shId) == null) {
            throw new ValidateException("报名信息不存在！");
        }
        return signUpFormService.getPrintFields(suId);
    }

    @Override
    public void importAdminRemark(Integer shId, Long suId, MultipartFile file) throws IOException {
        signUpFormService.importAdminRemark(shId, suId, file);
    }

    @Override
    public void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean userEdit) {
        signUpFormService.updateSingleFieldAns(fieldAnswer, userEdit);
    }

    // ===================== 证书委托 =====================
    @Override
    public void fillPackageFieldAnswersForCert(Integer certId, List<BatchCreateCertBo> certBoList) {
        signUpCertService.fillPackageFieldAnswersForCert(certId, certBoList);
    }

    @Override
    public void fillExamResultFieldsForCert(Integer shId, Integer certId, List<BatchCreateCertBo> certBoList) {
        signUpCertService.fillExamResultFieldsForCert(shId, certId, certBoList);
    }

    @Override
    public void fillSignUpSnapshotFieldsForCert(List<BatchCreateCertBo> certBoList) {
        signUpCertService.fillSignUpSnapshotFieldsForCert(certBoList);
    }

    @Override
    public void applyCert(ShipAddressCmd shipAddress, Long userId) {
        signUpCertService.applyCert(shipAddress, userId);
    }

    @Override
    public Map<String, Object> batchCreateCert(Integer shId, Long subjectId, List<Long> signUserIds, Integer signType, Long examinationId) {
        return signUpCertService.batchCreateCert(shId, subjectId, signUserIds, signType, examinationId);
    }

    @Override
    public void addToCertAward(XhySignUpInfo signUpInfo, XhySignUpUser signUpUser) {
        signUpCertService.addToCertAward(signUpInfo, signUpUser);
    }

    @Override
    public CertWithFields permitListWithSignInfo(Integer certId, Long signUserId, Integer shId) {
        return signUpCertService.permitListWithSignInfo(certId, signUserId, shId);
    }

    // ===================== 委托表决委托 =====================
    @Override
    public void checkIsCompanyDelegate(Integer shId, Long voteGroup, Long userId, Long memberId) {
        signUpDelegateService.checkIsCompanyDelegate(shId, voteGroup, userId, memberId);
    }

    @Override
    public Boolean getCompanyDelegated(Integer shId, Long suId, Long companyId) {
        return signUpDelegateService.getCompanyDelegated(shId, suId, companyId);
    }

    // ===================== 报名主流程委托（SignUpRegistrationService） =====================
    @Override
    public List<XhySignUpUser> getListByRequestId(Long requestId) {
        return signUpRegistrationService.getListByRequestId(requestId);
    }

    @Override
    public void updateRegisterStatusByIds(List<Long> ids, Integer registerStatus) {
        signUpRegistrationService.updateRegisterStatusByIds(ids, registerStatus);
    }

    @Override
    public void deleteByIds(List<Long> ids, Long optUserId) {
        signUpRegistrationService.deleteByIds(ids, optUserId);
    }

    @Override
    public Map<String, Object> getGivenList(Integer shId, Long suId, Integer page, Integer size, Integer buyType, String keyword, Integer type) {
        return signUpRegistrationService.getGivenList(shId, suId, page, size, buyType, keyword, type);
    }

    @Override
    public void auditRequest(Long requestId, Integer auditStatus, String note, Long optUserId) {
        signUpRegistrationService.auditRequest(requestId, auditStatus, note, optUserId);
    }

    @Override
    public RegistrationItem getRegistrationItem(Long requestId, Integer pageNum, Integer pageSize) {
        return signUpRegistrationService.getRegistrationItem(requestId, pageNum, pageSize);
    }

    @Override
    public RegistrationItem getSignUpDetailByDisCodeId(Long codeId, Integer pageNum, Integer pageSize) {
        return signUpRegistrationService.getSignUpDetailByDisCodeId(codeId, pageNum, pageSize);
    }

    @Override
    public void setMemberInfo(List<XhySignUpUser> list) {
        signUpRegistrationService.setMemberInfo(list);
    }

    @Override
    public void deleteSignRequest(Long requestId) {
        signUpRegistrationService.deleteSignRequest(requestId);
    }

    @Override
    public void batchSignUpByAdmin(SignUpByAdminVo signUpByAdminVo) {
        signUpRegistrationService.batchSignUpByAdmin(signUpByAdminVo);
    }

    @Override
    public List<RegistrationItem> getMyRegistration(Long userId, Long subjectId, Integer type) {
        return signUpRegistrationService.getMyRegistration(userId, subjectId, type);
    }

    @Override
    public Integer draw(Long signUserId, Long requestUser) {
        return signUpRegistrationService.draw(signUserId, requestUser);
    }

    @Override
    public int getDrawCount(Integer shId, Long suId) {
        return signUpRegistrationService.getDrawCount(shId, suId);
    }

    @Override
    public List<XhySignUpUser> getWxConsoleUsers(Integer shId, Long suId, Integer registerStatus, Integer checkStatus, String keyword) {
        return signUpRegistrationService.getWxConsoleUsers(shId, suId, registerStatus, checkStatus, keyword);
    }

    @Override
    public void signUpCancel(XhySignUpRequest request, Long optUserId) {
        signUpRegistrationService.signUpCancel(request, optUserId);
    }

    @Override
    public boolean signUpCancel(List<XhySignUpUser> signUpUsers, XhySignUpRequest request, boolean isPart) {
        return signUpRegistrationService.signUpCancel(signUpUsers, request, isPart);
    }

    @Override
    public void signUpRecover(Integer pyId) {
        signUpRegistrationService.signUpRecover(pyId);
    }

    @Override
    public void changeSignUser(XhySignUpUser signUpUser) {
        signUpRegistrationService.changeSignUser(signUpUser);
    }

    @Override
    public void validUserMobile(XhySignUpUser signUpUser, int type) {
        signUpRegistrationService.validUserMobile(signUpUser, type);
    }

    @Override
    public void updateBuyNum(Integer shId, Long requestId, Integer buyNum) {
        signUpRegistrationService.updateBuyNum(shId, requestId, buyNum);
    }

    @Override
    public List<XhySignUpUser> getOrderDetail(Long requestId, Integer shId) {
        return signUpRegistrationService.getOrderDetail(requestId, shId);
    }

    @Override
    public XhySignUpRequest signUpCommit(SignUpCommitDto signUpCommit, Long userId, Long memberId) {
        return signUpRegistrationService.signUpCommit(signUpCommit, userId, memberId);
    }

    @Override
    public void updateRegisterStatusByRequestId(Long requestId, int registrationStatus) {
        signUpRegistrationService.updateRegisterStatusByRequestId(requestId, registrationStatus);
    }

    @Override
    public SignUpUserDetailVo getSignUpUserList(Long requestId) {
        return signUpRegistrationService.getSignUpUserList(requestId);
    }

    @Override
    public SignUpRequestInfoVo getSignUpInfoByRequestId(Integer shId, Long requestId) {
        return signUpRegistrationService.getSignUpInfoByRequestId(shId, requestId);
    }

    @Override
    public List<Long> givenTicket(Long suId, List<MultiFeeDto> fees, List<Long> userIds, Integer codeNum, String remark) {
        return signUpRegistrationService.givenTicket(suId, fees, userIds, codeNum, remark);
    }

    @Override
    public List<Long> batchGivenTicket(Long suId, List<MultiFeeDto> fees, List<ActivityTicketGivenBo> jobIds, String remark) {
        return signUpRegistrationService.batchGivenTicket(suId, fees, jobIds, remark);
    }

    @Override
    public void deleteUser(Long signUserId, Long optUserId) {
        signUpRegistrationService.deleteUser(signUserId, optUserId);
    }

    @Override
    public String getSignUpImportExcel(Integer shId, Long suId) {
        return signUpRegistrationService.getSignUpImportExcel(shId, suId);
    }

    @Override
    public List<SignUpUserImportVo> importSignUpInfo(Integer shId, Long subjectId, Integer subjectType, MultipartFile file) throws IOException {
        return signUpRegistrationService.importSignUpInfo(shId, subjectId, subjectType, file);
    }

    @Override
    public void cancelRegistration(Long id, Long userId) {
        signUpRegistrationService.cancelRegistration(id, userId);
    }

    @Override
    public void cancelRegistrationAll(Long requestId, Long userId) {
        signUpRegistrationService.cancelRegistrationAll(requestId, userId);
    }

    @Override
    public Long createCompanyPreUser(XhySignUpUser signUpUser, List<MultiFeeDto> multiFees, Long companyId, Long operatorUserId, Long operatorMemberId, int source, boolean mmsSelfService) {
        return signUpRegistrationService.createCompanyPreUser(signUpUser, multiFees, companyId, operatorUserId, operatorMemberId, source, mmsSelfService);
    }

    @Override
    public void updateCompanyPreUser(Long signUserId, XhySignUpUser signUpUser, List<MultiFeeDto> multiFees, Long operatorUserId, Long operatorMemberId, boolean mmsSelfService) {
        signUpRegistrationService.updateCompanyPreUser(signUserId, signUpUser, multiFees, operatorUserId, operatorMemberId, mmsSelfService);
    }

    @Override
    public void validCompanyPreFinalize(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, boolean isLive, boolean mmsSelfService) {
        signUpRegistrationService.validCompanyPreFinalize(signUpInfo, signUpUsers, isLive, mmsSelfService);
    }

    @Override
    public void fillAgendaIdsForActivitySignUp(Integer shId, Long activityId, List<XhySignUpUser> signUpUsers) {
        signUpRegistrationService.fillAgendaIdsForActivitySignUp(shId, activityId, signUpUsers);
    }

    @Override
    public void finalizeCompanyPreUsers(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, XhySignUpRequest request, Long adminUserId, boolean isLive, boolean mmsSelfService) {
        signUpRegistrationService.finalizeCompanyPreUsers(signUpInfo, signUpUsers, request, adminUserId, isLive, mmsSelfService);
    }
}
