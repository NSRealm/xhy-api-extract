package com.shy.db.service;

import com.shy.db.dto.ActivityMemberNoticeQueryDto;
import com.shy.db.dto.ActivitySignUpNoticeQueryDto;
import com.shy.db.bo.SignBatchResultBo;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.vo.ActivityUserVo;
import com.shy.db.vo.ActivityPass;
import com.shy.db.vo.ReceiptSendUserVO;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
public interface ActivityUserService {

    Map<String, Object> getList(SignUpSearchBo searchBo);

    Map<String, Integer> getNum(Integer shId, Integer activityId);

    List<ActivityUserVo> getCheckUserList(Integer shId, Integer activityId, Date checkTime);

    Integer update(XhySignUpUser recode);

    Integer deleteLogic(Integer shId, Long id, Long optUserId);

    Map<String, Object> getActivityReport(Integer shId, Integer activityId);

    List<Long> selectCheckUserIdList(Integer shId, Integer activityId, boolean isMember);

    Integer findCheckedUserNum(Boolean isMember, Integer activityId, Integer shId);

    /**
     * 批量导出数据 不带压缩包 直接将数据导出到目标路径
     */
    void activityUserExportWithNoZip(Integer shId, Date startTime, Date endTime, Long taskId, String saveKey);

    String activityUserListForExport(SignUpSearchBo searchBo, Long taskId, boolean throwException);

    XhySignUpUser getActivityUserByUserId(Integer shId, Integer activityId, Long userId);

    List<XhySignUpUser> getByIds(List<Long> actUserIds);

    int sign(Integer shId, Integer activityId, Long userId, String signPic);

    /**
     * 现场多人报名：按「本人刚提交的那张报名单」代签一次。
     * <p>
     * 本人报名单（单内只有提交人自己）不代签，本人回详情页走原有签到；
     * 多人报名单按整单处理：单内「已报名(1) 且从没签过」的人一起签（提交人本人那一行也在其中）。
     * 线上单直接拒绝。活动要求本人现场签到（签名/拍照/定位/入场码）时一律不签，
     * 由前端按返回的 blockReason 给用户一句话（不允许静默）。
     *
     * @param shId       商会 id（同时校验活动归属）
     * @param activityId 活动 id
     * @param requestId  报名单 id（由提交/支付成功回调带回，服务端再校验提交人与 60 分钟新鲜度）
     * @param userId     当前登录人 user id（必须是报名单提交人）
     * @return 代签结果：签掉几人、还剩几人、为什么没签上
     */
    SignBatchResultBo updateCheckStatusByRequest(Integer shId, Integer activityId, Long requestId, Long userId);

    /**
     * 现场扫码报名单变为已报名后自动签到（对公到账、支付到账、审核通过都会进来）。
     * <p>
     * 与 {@link #updateCheckStatusByRequest} 的区别：那条是用户在场提交后立刻代签，
     * 要求登录人=提交人 + 60 分钟窗口；本方法由到账或审核事后触发，按 `xhy_sign_up_request.is_live` 判断来源。
     * 签谁：多人报名单按整单签（含提交人本人）；本人报名单只有 {@code signSingleOrder=true}（对公到账、审核通过）
     * 才签，支付到账不签——那种单的本人由详情页 /sign 自己签。
     * 活动已结束，或要求手写签名/拍照打卡/定位/入场码时不签。
     *
     * @param requestId       报名申请单 id
     * @param operatorUserId  签到人 check_admin（财务/审核人，或支付到账时的提交人）
     * @param signSingleOrder 是否也签「本人报名单」：支付到账传 false，对公到账/审核通过传 true
     * @return 本次签到人数；不满足条件（非现场单、非活动、活动已结束、要求本人签到、无待签的人）返回 0
     */
    int updateCheckStatusByOfflinePaid(Long requestId, Long operatorUserId, boolean signSingleOrder);

    /**
     * 活动签到打卡：扫码即完成，免签名、免提交，可重复打卡（每次新增一条打卡记录）。
     * 不改变报名记录的签到状态，只写签到记录（type=3），用于学分/考勤备查。
     *
     * @param shId       商会 id
     * @param activityId 活动 id
     * @param userId     打卡人 user id
     * @return 本次新增的打卡记录时间
     */
    Date checkIn(Integer shId, Integer activityId, Long userId);

    void signOut(Integer shId, Integer activityId, Long userId);

    ActivityPass getPass(Long id);

    /**
     * 管理端通行证：按当前登录租户校验报名记录归属，避免按 id 跨租户读取。
     */
    ActivityPass getPass(Long id, Integer shId);

    /**
     * 会员端通行证：匿名访问必须带报名配置 id（suId）并校验归属（该接口在免签名单内）；
     * 已登录访问允许省略 suId（活动详情页只传报名记录 id），传了则同样校验归属。
     */
    ActivityPass getPass(Long id, Long suId, Long userId);

    void updateById(XhySignUpUser activityUser);

    XhySignUpUser getById(Long actUserId);

    void updateNote(Long id, String note, Integer shId);

    void batchUpdateNote(List<Long> ids, String note, Integer shId);

    int getIncrease(Integer shId, Integer activityId, Date lastTime);


    Map<Long, Long> getRegisteredUser(Integer shId, Integer activityId, Boolean isMember);

//    void multipartRegistration(List<XhySignUpUser> activityUsers, Integer isLive, Long userId,
//                               Integer pyId, String outTradeNo, Integer codeNum, Integer activityId, Long feeId, Boolean offline);

    List<XhySignUpUser> getAgentList(Integer shId, Long userId, Integer activityId);

    Map<String, XhySignUpUser> getByActivityId(Integer shId, Integer activityId);

    void batchUpdate(List<XhySignUpUser> needUpdates);

    void batchInsert(List<XhySignUpUser> importList);

    List<XhySignUpUser> getListByActivityIdAndRegisterId(Long requestId, Integer page, Integer size);

    XhySignUpUser scanCode(String scanCode, Integer activityId, Long userId, Integer adminBranch);

    XhySignUpUser scanCode(String scanCode, Integer activityId, Long userId, Integer adminBranch, Integer shId);

    void updateCheckStatus(Long id, Integer checkStatus, Long userId);

    void updateCheckStatus(Long id, Integer checkStatus, Long userId, Integer shId);

    void updateCheckStatus(List<Long> ids, Integer checkStatus, Long userId);

    void updateCheckStatus(List<Long> ids, Integer checkStatus, Long userId, String note);

    void updateCheckStatus(List<Long> ids, Integer checkStatus, Long userId, String note, Integer shId);

    void addToAgenda(Long actUserId, Integer activityId, Integer shId, List<Long> agendaId);

    XhySignUpUser getByActivityNumber(String activityNumber);

    void updateTicketsRemark(Long requestId, String remark, Integer shId);

    Map<String, Object> getWxConsoleUsers(Integer shId, Integer activityId, Long suId, Integer registerStatus, Integer checkStatus, String keyword, Integer page, Integer size);

    /**
     * 批量删除报名用户
     *
     * @param shId 商会id
     * @param ids  删除的id
     */
    void batchDelete(Integer shId, List<Long> ids, Long optUserId);

    List<ReceiptSendUserVO> getResourceUsersToNotice(Integer shId, Integer resourceId, Integer activityId);

    List<Long> getUserIdsByResourceId(Integer shId, Integer activityId, Integer resourceId);

    void confirmLivePay(Long signUpUserId, Long userId, String payTicket, BigDecimal changeFee, Integer adminBranch);

    /**
     * 管理端确认现场缴费：报名记录必须属于当前登录租户。
     */
    void confirmLivePay(Long signUpUserId, Long userId, String payTicket, BigDecimal changeFee, Integer adminBranch, Integer shId);


    void updateSignPic(Long id, String signPic, Long userId);

    void updateCheckTime(Long id, Date checkTime, Long userId);

    void updateCheckTime(Long id, Date checkTime, Long userId, Integer shId);

    /**
     * 标记胸卡已打印，写入打印时间
     *
     * @param shId 商会 id，须与报名记录一致
     * @param id   活动报名记录 id（xhy_sign_up_user.id）
     * @return 打印时间
     */
    Date markNameCardPrinted(Integer shId, Long id);

    XhySignUpUser getActivityUserByUserIdWithPayInfo(Integer shId, Integer activityId, Long userId, String minaVersion);

    Map<String, Object> companyMembers(Integer shId, Integer activityId, Integer page, Integer limit,
                                       Integer jobId, Integer registrationStatus);

    Map<String, Object> companyMemberNotifyList(Integer shId, Integer activityId, Integer page, Integer limit, Integer jobId, Integer registrationStatus);

    /**
     * 参会者列表「单位视图」：按 company_id 聚合的报名单位分页数据（含会员等级、管理员姓名）。
     *
     * @param shId     商会 id
     * @param activityId 活动 id
     * @param page     页码
     * @param limit    每页条数
     * @param keyword  单位名称模糊搜索（可空）
     * @param jobId    会员等级（可空）
     */
    Map<String, Object> companySignStat(Integer shId, Integer activityId, Integer page, Integer limit,
                                        String keyword, Integer jobId);

    /**
     * 后台调整单位参会代表（投票人）：只读校验报名记录/单位/报名状态/活动是否会员大会，
     * 写入与日志留痕由报名域在同一事务内完成。
     *
     * @param shId        商会 id
     * @param signUpUserId 报名记录 id
     * @param delegate    true=设为参会代表，false=取消
     * @param opName      操作人姓名（写日志用）
     * @return 被替换/被取消的原代表姓名，未发生替换时返回 null
     */
    String updateCompanyDelegateSignUp(Integer shId, Long signUpUserId, Boolean delegate, String opName);

}
