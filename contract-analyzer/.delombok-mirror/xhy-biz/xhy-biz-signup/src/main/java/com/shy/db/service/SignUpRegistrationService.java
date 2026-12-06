package com.shy.db.service;

import com.shy.common.bo.TkPayNotifyBo;
import com.shy.db.bo.ActivityTicketGivenBo;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.dto.SignUpCommitDto;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.vo.RegistrationItem;
import com.shy.db.vo.SignUpByAdminVo;
import com.shy.db.vo.SignUpFieldInfoImportResultVo;
import com.shy.db.vo.SignUpFieldInfoImportVo;
import com.shy.db.vo.SignUpRequestInfoVo;
import com.shy.db.vo.SignUpUserDetailVo;
import com.shy.db.vo.SignUpUserImportVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 报名主流程子服务：报名提交/审核/取消/订单/导入/赠票/抽签/企业预报名。
 * 从 SignUpUserService 拆出，是报名核心流程的唯一归属。
 * 依赖方向：子服务 -> SignUpUserBasicService（叶子），禁止反向依赖门面。
 */
public interface SignUpRegistrationService {

    List<XhySignUpUser> getListByRequestId(Long requestId);

    void deleteByRequestId(XhySignUpRequest request);

    void updateRegisterStatusByIds(List<Long> ids, Integer registerStatus);

    void deleteByIds(List<Long> ids, Long optUserId);

    Map<String, Object> getGivenList(Integer shId, Long suId, Integer page, Integer size, Integer buyType, String keyword, Integer type);

    XhySignUpRequest multipartRegistration(List<XhySignUpUser> signUpUsers, Long userId, Long memberId, Boolean isLive,
                                           Long codeId, Integer codeNum, Long subjectId, Integer subjectType,
                                           Long shareUser, List<MultiFeeDto> multiFees, Integer selfRegister);

    void auditRequest(Long requestId, Integer auditStatus, String note, Long optUserId);

    /**
     * 批量审核/批量取消报名（上提自 {@code SignUpRequestService}：本实现属"报名主流程"语义，
     * 且需调用本服务的 auditRequest / cancelRegistrationAll，见 #4049 最后一环）
     */
    void batchAuditRequest(Integer shId, List<Long> requestIds, Integer auditStatus, String note, Long optUserId);

    /**
     * 组装报名人员的会员/用户展示字段（姓名、手机、单位、会员标识、活动标签等）。
     * 门面与外部（ActivityUserServiceImpl / SignUpRequestPreServiceImpl）经门面调用。
     */
    void setMemberInfo(List<XhySignUpUser> list);

    RegistrationItem getRegistrationItem(Long requestId, Integer pageNum, Integer pageSize);

    RegistrationItem getSignUpDetailByDisCodeId(Long codeId, Integer pageNum, Integer pageSize);

    void deleteSignRequest(Long requestId);

    void batchSignUpByAdmin(SignUpByAdminVo signUpByAdminVo);

    TkPayNotifyBo genActOrder(XhySignUpUser user, Integer type, SignUpByAdminVo vo, Integer branchId);

    List<RegistrationItem> getMyRegistration(Long userId, Long subjectId, Integer type);

    /**
     * 我的报名列表（跨活动）：查询用户在指定租户下的全部报名记录，并按活动时间范围过滤。
     * title 为可选的活动名称关键词（服务端过滤：先按标题查报名信息得 suIds 再 andIn，保证分页前命中目标）；
     * startTime/endTime 均可为空（空则不过滤对应条件）；返回按报名时间倒序的报名记录，
     * 记录内填充活动标题/活动时间等展示字段（供开放接口/智能体卡片使用）。
     */
    List<RegistrationItem> getMyRegistration(Integer shId, Long userId, String title, Date startTime, Date endTime);

    Integer draw(Long signUserId, Long requestUser);

    int getDrawCount(Integer shId, Long suId);

    List<XhySignUpUser> getWxConsoleUsers(Integer shId, Long suId, Integer registerStatus, Integer checkStatus, String keyword);

    void signUpCancel(XhySignUpRequest signUpRequest, Long optUserId);

    boolean signUpCancel(List<XhySignUpUser> signUpUsers, XhySignUpRequest request, boolean isPart);

    void signUpRecover(Integer pyId);

    void changeSignUser(XhySignUpUser signUpUser);

    void validUserMobile(XhySignUpUser signUpUser, int type);

    void updateBuyNum(Integer shId, Long requestId, Integer buyNum);

    List<XhySignUpUser> getOrderDetail(Long requestId, Integer shId);

    XhySignUpRequest signUpCommit(SignUpCommitDto signUpCommit, Long userId, Long memberId);

    void updateRegisterStatusByRequestId(Long requestId, int registrationStatus);

    SignUpUserDetailVo getSignUpUserList(Long requestId);

    SignUpRequestInfoVo getSignUpInfoByRequestId(Integer shId, Long requestId);

    boolean checkHasSignUpUser(Long requestId);

    List<Long> givenTicket(Long suId, List<MultiFeeDto> fees, List<Long> userIds, Integer codeNum, String remark);

    List<Long> batchGivenTicket(Long suId, List<MultiFeeDto> fees, List<ActivityTicketGivenBo> jobIds, String remark);

    void deleteUser(Long signUserId, Long optUserId);

    String getSignUpImportExcel(Integer shId, Long suId);

    /**
     * 会员端根据主题定位报名配置并生成动态导入模板，只允许直接多人报名场景使用。
     *
     * @param shId        当前协会
     * @param userId      当前小程序登录用户
     * @param subjectId   主题id
     * @param subjectType 主题类型
     * @return 模板文件地址
     */
    String getSignUpImportExcel(Integer shId, Long userId, Long subjectId, Integer subjectType);

    List<SignUpUserImportVo> importSignUpInfo(Integer shId, Long subjectId, Integer subjectType, MultipartFile file) throws IOException;

    /**
     * 会员端解析报名导入文件，只返回原始表单数据，不匹配或写入用户。
     *
     * @param shId        当前协会
     * @param userId      当前小程序登录用户
     * @param subjectId   主题id
     * @param subjectType 主题类型
     * @param file        导入文件
     * @return 逐行解析结果
     */
    List<SignUpUserImportVo> parseSignUpImport(Integer shId, Long userId, Long subjectId,
                                                Integer subjectType, MultipartFile file) throws IOException;

    /**
     * 生成「报名信息导入」模板：列 = 匹配键（身份证/手机号）+ 该活动对 C 端隐藏（onShow=0）的字段。
     *
     * @return 模板文件地址
     */
    String getFieldInfoImportExcel(Integer shId, Long suId);

    /**
     * 导入预检：只校验不落库，返回逐行结果（匹配情况、值变化、错误原因）。
     */
    List<SignUpFieldInfoImportVo> precheckFieldInfoImport(Integer shId, Long suId, MultipartFile file) throws IOException;

    /**
     * 导入报名信息（回填/覆盖对 C 端隐藏的字段），可选覆盖已有值与导入后通知。
     */
    SignUpFieldInfoImportResultVo importFieldInfo(Integer shId, Long suId, MultipartFile file, Boolean overwrite, Boolean notify) throws IOException;

    void cancelRegistration(Long id, Long userId);

    void cancelRegistrationAll(Long requestId, Long userId);

    Long createCompanyPreUser(XhySignUpUser signUpUser, List<MultiFeeDto> multiFees, Long companyId,
                              Long operatorUserId, Long operatorMemberId, int source, boolean mmsSelfService);

    void updateCompanyPreUser(Long signUserId, XhySignUpUser signUpUser, List<MultiFeeDto> multiFees,
                              Long operatorUserId, Long operatorMemberId, boolean mmsSelfService);

    /**
     * 单位预报名转正式前按整批最终报名人重放正式报名准入。
     */
    void validCompanyPreFinalize(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers, boolean isLive,
                                 boolean mmsSelfService);

    void fillAgendaIdsForActivitySignUp(Integer shId, Long activityId, List<XhySignUpUser> signUpUsers);

    void finalizeCompanyPreUsers(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers,
                                 XhySignUpRequest request, Long adminUserId, boolean isLive,
                                 boolean mmsSelfService);
}
