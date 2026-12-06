package com.shy.db.service;

import com.shy.common.dto.MemberSignUpStatDto;
import com.shy.common.dto.export.ActivityCompanyStatExportDto;
import com.shy.common.dto.export.ActivityMemberExportDto;
import com.shy.db.bo.CompanyMembersBo;
import com.shy.db.bo.CompanySignStatBo;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.bo.ZpActivityUserListForReport;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.vo.MemberLatestUpdateVo;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 报名用户基础读写子服务：报名用户主数据的读 + 基础写方法，以及报名用户的查询/统计/报表。
 * 作为各子服务共用的"叶子"底座，避免子服务反向依赖门面。
 * 从 SignUpUserService 拆出。
 */
public interface SignUpUserBasicService {

    XhySignUpUser getById(Long id);

    XhySignUpUser getByIdAndShId(Long id, Integer shId);

    List<XhySignUpUser> getByIds(List<Long> ids);

    /**
     * 查询有效报名记录（未取消且已生成 request 的最新一条）。
     */
    XhySignUpUser getEffectiveUser(Integer shId, Long suId, Long userId);

    /**
     * 查询最近一次报名记录（优先有效记录，否则最近一条）。
     */
    XhySignUpUser getUserLastSignUp(Integer shId, Long suId, Long userId);

    /**
     * 查询已报名用户（按是否会员过滤），返回 userId -> memberId。
     */
    Map<Long, Long> getRegisteredUserByIsMember(Integer shId, Long suId, Boolean isMember, Long tagId, Integer status, String activityKeyword, Long agendaId);

    List<XhySignUpUser> findByUserIds(Integer shId, Long suId, List<Long> userIds);

    List<XhySignUpUser> findByMobiles(Integer shId, Long suId, List<String> mobiles);

    void batchUpdate(List<XhySignUpUser> needUpdates);

    Integer updateById(XhySignUpUser signUpUser);

    int logicDeleteById(Long id);

    /**
     * 回填报名人员的参会单位名称（delegateCompany -> companyName）。
     */
    void setDelegateCompanyName(List<XhySignUpUser> signUpUsers);

    // ===================== 写入 / 轻量查询 / 叶子更新 =====================

    /**
     * 按报名答案生成本场资料及单位关联，不修改用户档案；只在新增或显式修改报名资料时调用。
     */
    void fillRegistrationProfileSnapshot(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers);

    /**
     * 批量写入报名人员（统一补全 companyId）。
     */
    void batchInsert(List<XhySignUpUser> userList);

    /**
     * 按主体删除报名数据（报名人 + 报名请求 + 报名配置）。
     */
    void deleteBySubjectIdAndType(Integer shId, Long subjectId);

    XhySignUpUser getByScanCode(String scanCode);

    XhySignUpUser getRegisterBySuIdAndUserId(Long userId, Long suId);

    boolean getRegisteredUserExist(Integer shId, Long suId);

    XhySignUpUser searchByUsernameAndMobile(String username, String mobile, Integer shId, Long subjectId);

    XhySignUpUser searchOwnedByUsernameAndMobile(String username, String mobile, Integer shId, Long subjectId, Long userId);

    List<XhySignUpUser> findByUserIdAndSuIds(Integer shId, Long userId, List<Long> suIds);

    void updateExpireTime(Long signUserId, Date expireTime);

    void updateReminder(List<Long> id, String reminder);

    void updateAdminNote(List<Long> id, String note);

    // ===================== 查询 / 统计 / 报表 =====================

    List<XhySignUpUser> getActivityUserList(SignUpSearchBo searchBo);

    int getRegistrationNum(Integer shId, Long suId);

    int getRegistrationCompanyNum(Integer shId, Long suId);

    int getCancelUserCount(Integer shId, Long suId);

    Map<Long, Long> getRegisteredUserIds(Integer shId, Long suId);

    List<XhySignUpUser> getRegisteredList(Integer shId, Long suId);

    List<XhySignUpUser> getRegisteredList(Integer shId, Long suId, Long groupId);

    List<XhySignUpUser> getAgentList(Long suId, Long userId);

    int getIncrease(Long suId, Date lastTime);

    Map<Long, Integer> getRegisterAlreadyNum(Integer shId, List<Long> suIds);

    /**
     * 取「已报名人数」用于人数上限校验：培训扣掉「报名人都已过期」的历史报名请求占用的名额，
     * 其他报名类型与 {@link #getRegisterAlreadyNum} 口径一致。
     * 提交报名与支付校验必须都走本方法，避免一边允许重新报名、另一边仍按未过期口径判超限。
     */
    int getEffectiveRegisterAlreadyNum(Integer shId, Long suId, Integer signUpType);

    List<ZpActivityUserListForReport> getUserListForReport(SignUpSearchBo searchBo);

    Map<Long, Integer> getActivityRegisterSuccessCount(int shId, List<Long> suIds);

    /**
     * 单位会员报名统计/未报名名单（已改造为拆分查询，分页在实现内处理）：
     * registrationStatus=1 已报名；其它值 未报名。
     * 注意：分页必须由本方法内部执行（拆分查询的集合查询需先于 startPage 执行），调用方不要再 startPage。
     */
    List<CompanyMembersBo> getCompanyMembers(Integer shId, Long suId, Integer jobId, Integer registrationStatus, Integer branchId,
                                             Integer page, Integer limit);

    List<Long> getActUserByChannelSource(Integer shId, Long suId, String channelSource);

    List<XhySignUpUser> getSignUpSucess(Long requestId);

    Map<Long, List<XhySignUpUser>> findSignUpSucUserBySuIds(Integer shId, List<Long> suIds);

    Map<String, Object> getSignUsersByCompanyName(Long suId, String companyName, Integer page, Integer size);

    Map<String, Object> getAgendaUsers(Long suId, Long agendaId, Long groupId, Integer page, Integer size, String sortBy);

    Map<String, Object> getModifyLogs(Integer shId, Long suId, String username, Integer page, Integer size);

    List<MemberLatestUpdateVo> getUserLatestUpdate(Integer shId, Long userId);

    List<MemberSignUpStatDto> memberSignUpStat(Integer shId, Integer type, Date startTime, Date endTime);

    Integer statSignUpData(Integer shId, String startDate, String endDate);

    List<Map<String, Object>> statSignUpDataList(Integer shId, Date startDate, Date endDate);

    String exportSignUpMember(ActivityMemberExportDto activityMemberExportDto);

    /**
     * 参会者列表「单位视图」：按 company_id 聚合的报名单位分页数据（含会员等级与管理员回填）。
     * <p>分页由本方法内部执行（聚合查询必须先于 startPage 的集合查询），调用方不要再 startPage。</p>
     *
     * @param shId    协会 id
     * @param suId    报名事项 id
     * @param keyword 单位名称模糊搜索（可空）
     * @param jobId   会员等级（可空）
     * @param page    页码
     * @param limit   每页条数
     */
    List<CompanySignStatBo> getCompanySignStat(Integer shId, Long suId, String keyword, Integer jobId,
                                               Integer page, Integer limit);

    /**
     * 参会者列表「单位视图」：批量取当页单位下的报名人员（含报名票种），供列表一次返回、前端展开不再请求。
     *
     * @param companyIds 当页单位 id
     */
    List<XhySignUpUser> getCompanySignUsers(Integer shId, Long suId, List<Long> companyIds);

    /**
     * 参会者列表「单位视图」导出：与列表同源同筛选，不分页返回全部单位行。
     */
    List<CompanySignStatBo> getCompanySignStatForExport(Integer shId, Long suId, String keyword, Integer jobId);

    /**
     * 参会者列表「单位视图」导出：装配 Excel 并上传 COS，返回文件地址。
     */
    String exportCompanySignStat(ActivityCompanyStatExportDto exportDto);

    /**
     * 后台调整单位参会代表（投票人）：同单位互斥 + 写报名修改日志，单事务。
     *
     * @param shId         协会 id
     * @param suId         报名事项 id（互斥范围为 suId + companyId）
     * @param companyId    报名单位 id
     * @param signUpUserId 报名记录 id
     * @param delegate     true=设为代表，false=取消
     * @param opName       操作人姓名（写日志用）
     * @return 被替换/被取消的原代表姓名，未发生替换时返回 null
     */
    String updateCompanyDelegateSignUp(Integer shId, Long suId, Long companyId, Long signUpUserId,
                                       Boolean delegate, String opName);

    Map<String, Object> getList4Mina(Integer shId, Long activityId, Integer page, Integer limit);
}
