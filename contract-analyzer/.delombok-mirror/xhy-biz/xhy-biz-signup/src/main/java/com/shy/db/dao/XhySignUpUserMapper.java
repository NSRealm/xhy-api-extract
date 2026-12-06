package com.shy.db.dao;

import com.shy.common.dto.MemberSignUpStatDto;
import com.shy.db.bo.*;
import com.shy.db.dto.CompanyMemberSignUpInfo;
import com.shy.db.entity.ZpUserModifyLog;
import com.shy.db.vo.*;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySignUpUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 部分返回类型使用原始 {@link List}，以便本模块在不依赖 xhy-db 内大量 BO/VO 的前提下完成编译；运行时仍由 MyBatis 按 XML 映射为具体类型。
 */
@Mapper
@SuppressWarnings("rawtypes")
public interface XhySignUpUserMapper extends CustomerMapper<XhySignUpUser> {

    Integer findCheckedUserNum(@Param("isMember") Boolean isMember, @Param("suId") Long suId,
                               @Param("shId") Integer shId);

    Integer findCheckOutUserNum(@Param("isMember") Boolean isMember, @Param("suId") Long suId,
                                @Param("shId") Integer shId);

    int getRegistrationNum(@Param("shId") Integer shId, @Param("suId") Long suId);

    int getRegistrationCompanyNum(@Param("shId") Integer shId, @Param("suId") Long suId);

    int getCheckCount(@Param("shId") Integer shId, @Param("suId") Long suId);

    List<ActivityUserVo> getCheckUserList(@Param("shId") Integer shId, @Param("suId") Long suId,
                                          @Param("checkTime") Date checkTime);

    List<Long> selectCheckUserIdList(@Param("shId") Integer shId, @Param("suId") Long suId, @Param("isMember") boolean isMember);

    /**
     * 活动表决：已报名的参会代表行（未去重）。SQL 只粗筛"单位代表或带会员 id"，精确身份由服务层按 member_type 判定。
     */
    List<XhySignUpUser> selectRegisteredAttendeeRows(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动表决：按关键字匹配本活动已报名参会代表的 userId（姓名/报名时单位名称），供执行人列表搜索用。
     */
    List<Long> selectAttendeeUserIdsByKeyword(@Param("shId") Integer shId, @Param("suId") Long suId,
                                              @Param("keyword") String keyword);

    /**
     * 活动表决：按 userId 批量取本活动有效报名行（执行人列表回填单位/会员身份/手机号）。
     * <p>排序：单位代表优先、报名时间倒序，调用方取每个 userId 的第一条即可（与名单去重口径一致）。</p>
     */
    List<XhySignUpUser> selectAttendeeRowsByUserIds(@Param("shId") Integer shId, @Param("suId") Long suId,
                                                    @Param("userIds") List<Long> userIds);

    int getCancelUserCount(@Param("shId") Integer shId, @Param("suId") Long suId);

    List<ZpActivityUserListForReport> selectUserListForReport(@Param("searchBo") SignUpSearchBo searchBo);

    List<ActivityBanquetCustomer> getUserListForBanquet(@Param("suId") Long suId, @Param("resourceId") Integer resourceId,
                                                        @Param("shId") Integer shId, @Param("username") String username, @Param("seated") Boolean seated,
                                                        @Param("agendaId") Long agendaId,
                                                        @Param("sortType") Integer sortType, @Param("sortFiled") Integer sortFiled,
                                                        @Param("jobId") Integer jobId);

    Integer getActNumBySuId(@Param("suId") Long suId);

    List<ReceiptSendUserVO> getUserListToNotice(@Param("shId") Integer shId, @Param("status") Integer status,
                                                @Param("suId") Long suId, @Param("tagId") Long tagId, @Param("agendaId") Long agendaId);

    List<RegistrationItem> getGivenList(@Param("shId") Integer shId, @Param("suId") Long suId,
                                        @Param("buyType") Integer buyType, @Param("keyword") String keyword,
                                        @Param("type") Integer type);

    Integer getGivenBuyNum(@Param("shId") Integer shId, @Param("suId") Long suId, @Param("buyType") Integer buyType,
                           @Param("keyword") String keyword, @Param("type") Integer type);

    List<XhySignUpUser> getActivityUserList(@Param("searchBo") SignUpSearchBo searchBo);

    List<XhySignUpUser> getListByAgendaId(@Param("shId") Integer shId, @Param("suId") Long suId, @Param("agendaId") Long agendaId);

    List<XhySignUpUser> getRegisteredUserByIsMember(@Param("shId") Integer shId, @Param("suId") Long suId,
                                                    @Param("isMember") Boolean isMember, @Param("tagId") Long tagId,
                                                    @Param("status") Integer status, @Param("activityKeyword") String activityKeyword, @Param("agendaId") Long agendaId);

    List<XhySignUpUser> getWxConsoleUsers(@Param("shId") Integer shId, @Param("suId") Long suId,
                                          @Param("registerStatus") Integer registerStatus, @Param("checkStatus") Integer checkStatus,
                                          @Param("keyword") String keyword);

    List<XhySignUpUser> getSignUsersByCompanyName(@Param("suId") Long suId, @Param("companyName") String companyName);

    int getGroupUserCount(@Param("suId") Long suId, @Param("groupId") Long groupId);

    List<AgendaUserVo> getAgendaUsers(@Param("suId") Long suId, @Param("agendaId") Long agendaId, @Param("groupId") Long groupId, @Param("sortBy") String sortBy);

    List<ActivityTagSort> getExistTags(@Param("shId") Integer shId, @Param("suId") Long suId);

    List<XhySignUpUser> getBySuIdAndTagIdWithSort(@Param("suId") Long suId, @Param("tagId") Long tagId);

    /**
     * 取报名人员「排序最靠前」的活动身份（多标签模型下一个人可能有多个身份，取 sort_order 最小那个）。
     * 与列表按身份排序的口径保持一致，用于手工拖拽排序时确定分组。
     */
    Long getFirstTagIdBySignUserId(@Param("signUserId") Long signUserId);

    List<XhySignUpUser> getSignUpDetailByDisCodeId(@Param("codeId") Long codeId);

    XhySignUpUser searchByUsernameAndMobile(@Param("shId") Integer shId, @Param("username") String username,
                                            @Param("mobile") String mobile, @Param("suId") Long suId);

    /**
     * 仅查询当前用户本人或本人代报名的记录，避免姓名+手机号跨用户枚举。
     */
    XhySignUpUser searchOwnedByUsernameAndMobile(@Param("shId") Integer shId, @Param("username") String username,
                                                 @Param("mobile") String mobile, @Param("suId") Long suId,
                                                 @Param("userId") Long userId);

    Integer getMaxDrawNo(@Param("suId") Long suId);

    List<ReceiptSendUserVO> getResourceUsersToNotice(@Param("shId")Integer shId, @Param("resourceId")Integer resourceId, @Param("activityId")Integer activityId);

    List<Long> getUserIdsByResourceId(@Param("shId")Integer shId, @Param("activityId")Integer activityId, @Param("resourceId")Integer resourceId);

    int getCheckCompanyCount(@Param("shId") Integer shId, @Param("suId") Long suId);

    List<CompanyMemberSignUpInfo> getRegisterNumGroupByCompany(@Param("shId") Integer shId, @Param("suId") Long suId,
                                                            @Param("branchId") Integer branchId);

    List<CompanyMemberSignUpInfo> getCheckNumGroupByCompany(@Param("shId") Integer shId, @Param("suId") Long suId,
                                                         @Param("branchId") Integer branchId);

    List<BatchCreateCertBo> getNoMcSignUser(@Param("shId") Integer shId, @Param("suId") Long suId,
                                            @Param("needPass") boolean needPass, @Param("needSign") boolean needSign,
                                            @Param("signUserIds") List<Long> signUserIds);

    List<MemberLatestUpdateVo> getUserLatestUpdate(@Param("shId") Integer shId, @Param("userId") Long userId);

    Integer statSignUpData(@Param("shId") Integer shId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    List<Map<String, Object>> statSignUpDataList(@Param("shId") Integer shId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    List<ActivityRegisterCountBo> getActivityRegisterSuccessCount(@Param("shId") int shId, @Param("suIds") List<Long> suIds);

    void clearTagId(@Param("shId") Integer shId, @Param("signUserId") Long signUserId);

    List<Long> getRequestIdByCondition(@Param("keyword") String keyword, @Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 本次活动已有人报名的单位集合，只使用报名保存的单位，供未报名名单排除。
     */
    List<Long> getRegisteredCompanyIds(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 本次活动各"已报名单位"的报名/签到时间：按公司聚合，同一单位多人报名时取最早时间。
     * 拆分查询的第一步，结果集为参与单位数（百级），此查询不能分页。
     */
    List<CompanyMembersBo> getRegisteredCompanyTimes(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 按公司id批量取单位会员行（含公司名、岗位）：拆分查询的第二步（分页查询），
     * 公司id 来自 {@link #getRegisteredCompanyTimes}，量级为参与单位数。
     */
    List<CompanyMembersBo> getCompanyMembersByCompanyIds(@Param("shId") Integer shId, @Param("suId") Long suId,
                                                         @Param("companyIds") List<Long> companyIds,
                                                         @Param("jobId") Integer jobId, @Param("branchId") Integer branchId);

    /**
     * 未报名单位会员 = 全部单位会员 − 已报名单位（excludeCompanyIds）；
     * 不再判断"该单位下是否有 user"（没有 user 的单位同样属于未报名）。
     */
    List<CompanyMembersBo> getUnRegisterCompanyMembers(@Param("shId") Integer shId, @Param("jobId") Integer jobId,
                                                       @Param("branchId") Integer branchId,
                                                       @Param("excludeCompanyIds") List<Long> excludeCompanyIds);

    /**
     * 参会者列表「单位视图」：按 company_id 聚合报名记录（报名人数、最早报名时间、最早签到时间）。
     * <p>只查报名记录表，不 join 会籍，避免同一单位多条会籍把人数放大；会籍信息由
     * {@link #getCompanyJobsByCompanyIds} 回填。</p>
     *
     * @param shId    协会 id
     * @param suId    报名事项 id
     * @param keyword 单位名称模糊搜索（可空）
     * @param jobId   会员等级（单位会籍 jobId，可空）
     */
    List<CompanySignStatBo> getCompanySignStat(@Param("shId") Integer shId, @Param("suId") Long suId,
                                               @Param("keyword") String keyword, @Param("jobId") Integer jobId);

    /**
     * 参会者列表「单位视图」：批量取当页单位下的报名人员（只取报名成功 1、6），一次查询避免展开时逐个加载。
     */
    List<XhySignUpUser> getCompanySignUsers(@Param("shId") Integer shId, @Param("suId") Long suId,
                                            @Param("companyIds") List<Long> companyIds);

    /**
     * 按 companyId 批量取单位会籍的会员等级与管理员（参会者列表「单位视图」回填用）。
     * <p>同一单位多条会籍时按 sort_order 升序，调用方取第一条。</p>
     */
    List<CompanySignStatBo> getCompanyJobsByCompanyIds(@Param("shId") Integer shId,
                                                       @Param("companyIds") List<Long> companyIds);

    List<Long> getActUserByChannelSource(@Param("shId") Integer shId, @Param("suId") Long suId, @Param("channelSource") String channelSource);

    List<ZpUserModifyLog> getModifyLogs(@Param("shId") Integer shId, @Param("suId") Long suId, @Param("username") String username);

    List<MemberSignUpStatDto> memberContactSignUpStat(@Param("shId") Integer shId, @Param("type") Integer type,
                                               @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    List<MemberSignUpStatDto> memberDelegateSignUpStat(@Param("shId") Integer shId, @Param("type") Integer type,
                                                       @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    List<XhySignUpUser> getList4Mina(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 参会人员统计（与参会列表同一套 from：sign_up_user + 有效用户 inner join）
     */
    ActivityBoardAttendeeVo getBoardAttendeeStats(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 参会人员会员占比（仅统计已报名成功记录）
     */
    List<BoardItemVo> getBoardAttendeeMemberPie(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 按支付单 id 批量查出参会者行（含报名状态），由 SPI 按人拼接展示名。
     */
    List<PaySubjectUserBo> getPaySubjectInfoByPayIds(@Param("payIds") List<Integer> payIds, @Param("shId") Integer shId);

    /**
     * 按报名人用户名反查匹配的支付单 id。
     */
    List<Integer> getPayIdsByMemberName(@Param("shId") Integer shId, @Param("memberName") String memberName);

    /**
     * 被支付对象名称反查（已选事项时用）：subject_id → su_id → request_id 三跳，
     * 只扫该事项下的报名人，避免为一个名称扫描整租户（甚至全平台）报名人表。
     */
    List<Integer> getPayIdsBySubjectAndPaySubjectName(@Param("shId") Integer shId,
                                                      @Param("subjectId") Long subjectId,
                                                      @Param("paySubjectName") String paySubjectName);

    /**
     * 按签到状态/参会人反查匹配的支付单 id（仅活动/培训/考试报名 3/5/6），
     * 保留老 SQL「支付人 OR 参会人」语义：支付人命中时需同时存在满足签到条件的参会人。
     */
    List<Integer> getPayIdsByCheckStatusAndUsers(@Param("shId") Integer shId, @Param("checkStatus") Integer checkStatus,
                                                 @Param("userIds") List<Long> userIds);

}
