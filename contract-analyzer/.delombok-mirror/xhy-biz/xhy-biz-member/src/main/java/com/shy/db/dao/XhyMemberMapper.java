package com.shy.db.dao;

import cn.hutool.core.date.DateTime;

import com.shy.common.vo.MemberListItem;
import com.shy.common.vo.MemberOverviewVo;
import com.shy.common.vo.MemberStatVo;
import com.shy.common.vo.MembershipStatVo;
import com.shy.db.bo.CompanyMapSearchBo;
import com.shy.db.bo.MemberMapSearchBo;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.bo.UserBranchJobSortRange;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface XhyMemberMapper extends CustomerMapper<XhyMember> {

    /** 缴费权益比较前锁定当前会员，避免不同订单并发时从旧快照回退权益。 */
    XhyMember selectByIdForUpdate(@Param("id") Long id);

    void clearTime(@Param("id") Long id, @Param("joinTime") Date joinTime, @Param("expireTime") Date expireTime);

    int updateCustomFeeConfig(@Param("shId") Integer shId, @Param("memberId") Long memberId,
                              @Param("customFee") BigDecimal customFee,
                              @Param("customFeePriceConfig") String customFeePriceConfig);

    List<ZpUserListForMap> getUserWithBranchListForMap(@Param("bo") MemberMapSearchBo searchBo, @Param("memberIds") List<Long> memberIds, @Param("memberRegions") List<String> memberRegions, @Param("companyIds") List<Long> companyIds);

    List<HonestyMember> getListByShIdAndPartake(@Param("shId") Integer shId, @Param("partake") Boolean partake, @Param("mobile") String mobile, @Param("username") String username);

    void updateExpireTime2Null(@Param("memberIds") List<Long> memberIds, @Param("shId") Integer shId);

    List<ZpMemberSession> getCurrentMembers(Integer shId);

    /**
     * 会员/会费数据接口-会员分页基础行（open/ai/stat/memberData 专用）：
     * 取会员 id/关联主键（后续按会员批量读答案），只带 `sh_id`+`deleted=0`，可选 `member_type` 与 `branch_id`；
     * 由 Service 用 PageHelper 包分页，**按会员 id 排序**保证翻页稳定。
     */
    List<MemberAnalysisBaseRowDto> selectAnalysisBaseRows(@Param("shId") Integer shId,
                                                          @Param("memberType") Integer memberType,
                                                          @Param("branchId") Integer branchId);

    /**
     * 会员/会费数据接口-缴费记录分页行（open/ai/stat/feeData 专用）：
     * 只取**已生效**的缴费记录（`effective=1 AND deleted=0`），原始字段直接给出去，
     * 不做"应缴/未缴"等口径计算（口径判断交给 agent）；由 Service 用 PageHelper 包分页。
     */
    List<FeeRecordRowDto> selectFeePageRows(@Param("shId") Integer shId,
                                           @Param("memberType") Integer memberType,
                                           @Param("branchId") Integer branchId);

    /**
     * 会员数据版本（open/ai/stat/dataVersion 与 memberData 出参 `dataVersion` 用）：
     * 由"会员表 max(id)/行数/max(update_time)"与"会员表单答案表 max(update_time)"组成，
     * 用于判断 agent 的客户端缓存是否还有效（改了资料或答案，版本即变）。
     */
    List<String> selectMemberDataVersionParts(@Param("shId") Integer shId,
                                              @Param("memberType") Integer memberType,
                                              @Param("branchId") Integer branchId);

    /**
     * 会员表单答案表的最后更新时间（并入会员数据版本）：字段答案改动会刷新 `xhy_form_answer.update_time`，
     * 单看会员表 update_time 抓不到"只改了资料字段"的情况，故两处一起算。
     */
    String selectMemberAnswerVersionParts(@Param("shId") Integer shId, @Param("formIds") List<Long> formIds);

    /**
     * 会费数据版本：由缴费记录 max(id)/行数/max(update_time) 组成（只看已生效记录）。
     */
    List<String> selectFeeDataVersionParts(@Param("shId") Integer shId,
                                           @Param("memberType") Integer memberType,
                                           @Param("branchId") Integer branchId);

    List<ZpMyJobList> selectJobList(@Param("memberId") Long memberId, @Param("shId") Integer shId);

    ZpMyJobMemShipList getJobMembership(@Param("memberId") Long memberId, @Param("shId") Integer shId);

    List<ZpPhoneList> getPhoneListByOrg(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("username") String username,
                                        @Param("jobId") Integer jobId, @Param("notShownJobIds") List<Integer> notShownJobIds,
                                        @Param("orgId") Integer orgId, @Param("memberRegions") String memberRegions,
                                        @Param("nativeCodes") String nativeCodes, @Param("nativeCode") String nativeCode,
                                        @Param("sort") Integer sort,
                                        @Param("companyIds") List<Long> companyIds, @Param("companyRegion") Integer companyRegion);

    int getExpiredCount(@Param("shId") Integer shId, @Param("expired") boolean expired, @Param("nextMonth") DateTime nextMonth,
                        @Param("overdueStartTime") Date overdueStartTime,
                        @Param("adminBranch") Integer adminBranch, @Param("adminId") Long adminId,
                        @Param("jobId") Integer jobId);

    List<MemberExpireInfo> getExpiredMembers(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("expireTime") Date expireTime,
                                             @Param("keyword") String keyword, @Param("expired") Boolean expired,
                                             @Param("adminId") Long adminId, @Param("sort") String sort, @Param("regionCode") String regionCode,
                                             @Param("jobId") Integer jobId);

    List<ZpUserListForMap> getCompanyMap(@Param("shId") Integer shId, @Param("keyword") String keyword, @Param("regionCode") String regionCode);

    ZpRole getRoleByMemberId(@Param("shId") Integer shId, @Param("memberId") Long memberId);

    List<MemberWithUserVo> getSettleUserList(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("keyword") String keyword, @Param("field") String field);

    Long getMemberIdByCompanyName(@Param("shId") Integer shId, @Param("companyName") String companyName);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("sortOrder") Integer sortOrder);

    void updateSortByAdd(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("sortOrder") Integer sortOrder, @Param("count") int addCount);

    List<SimpleMemberInfoDto> getAllMember(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("memberType") Integer memberType);

    /**
     * 导入时按文件里的唯一标识反查已有会员，避免加载整个租户的会员。
     * 结果集与 getAllMember 同形状，但不带 branch_id 过滤：调用方用「分支 + 手机号/单位名」组键匹配，
     * 多出的分支不会命中，行为与按分支全量加载一致。
     * tags 由调用方按会员类型准备：单位会员给单位名称、其它类型给手机号（与 memberTag 的定义一致）。
     */
    List<SimpleMemberInfoDto> getImportCandidates(@Param("shId") Integer shId, @Param("memberType") Integer memberType,
                                                  @Param("tags") List<String> tags);

    UserBranchJobSortRange getSortRangeByShIdAndJobId(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("jobId") Integer jobId);

    List<XhyMember> getByShIdAnBranchId(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("jobId") Integer jobId);

    List<MemberExpireInfo> memberShipStatusList(@Param("shId") Integer shId, @Param("payed") Boolean payed,
                                                @Param("year") String year, @Param("keyword") String keyword,
                                                @Param("branchId") Integer branchId, @Param("jobId") Integer jobId);

    List<MemberExpireInfo> statMemberFee(@Param("shId") Integer shId, @Param("branchId") Integer branchId,
                                         @Param("startYear") Date startYear,@Param("endYear") Date endYear);

    List<Long> getOweFeeMembersByCompanyIds(@Param("shId") Integer shId, @Param("companyIds") List<Long> companyIds);

    List<Long> getOweFeeMembersByUserIds(@Param("shId") Integer shId, @Param("userIds") List<Long> userIds);

    List<Map<Integer, Integer>> getMemberCount(@Param("shId") Integer shId);

    List<MemberExpireInfo> getMembersByCompanyNameOrUsername(@Param("shId") Integer shId, @Param("keyword") String keyword);

    Long getExistPersonalMember(@Param("shId") Integer shId, @Param("mobile") String mobile, @Param("branchId") Integer branchId);

    int checkMobileIsMember(@Param("shId") Integer shId, @Param("mobile") String mobile);

    XhyMember checkCompanyIsMember(@Param("shId") Integer shId, @Param("companyName") String companyName, @Param("checkExpired") Boolean checkExpired);

    int checkUserInMembers(@Param("userId") Long userId, @Param("memberIds") List<Long> memberIds);

    /**
     * 会员列表（列表/导出共用）。
     *
     * @param independentBranch 是否开启独立运营分会：未开启（代管模式）时会员等级只有总会一套、
     *                          没有可维护的组内序号，选中等级也按入会时间排序
     */
    List<MemberListItem> getMembersByCondition(@Param("bo") MemberSearchBo memberSearchBo, @Param("companyIds") List<Long> companyIds,
                                               @Param("memberRegions") String memberRegions, @Param("currentAdmin") Long currentAdmin,
                                               @Param("nativeRegions") String nativeRegions,
                                               @Param("memberIds") List<Long> memberIds, @Param("userIds") List<Long> userIds,
                                               @Param("isCommittee") boolean isCommittee, @Param("certId") Integer certId,
                                               @Param("independentBranch") boolean independentBranch);

    int countMembersByCondition(@Param("bo") MemberSearchBo memberSearchBo);

    /**
     * 按会员等级（job_id）统计当前筛选条件下的会员数。
     *
     * <p>筛选条件与 {@link #getMembersByCondition} 共用 XML 片段，但<b>不含</b>已选等级（{@code bo.jobId}），
     * 供会员列表左侧等级栏的人数徽标使用：切换等级时人数保持不变。</p>
     */
    List<MemberJobCountVo> countMembersByJob(@Param("bo") MemberSearchBo memberSearchBo, @Param("companyIds") List<Long> companyIds,
                                             @Param("memberRegions") String memberRegions, @Param("currentAdmin") Long currentAdmin,
                                             @Param("nativeRegions") String nativeRegions,
                                             @Param("memberIds") List<Long> memberIds, @Param("userIds") List<Long> userIds,
                                             @Param("certId") Integer certId);

    List<XhyMember> findAllMembers(@Param("shId") Integer shId, @Param("startTime") String startTime, @Param("endTime") String endTime);

    Map<String, String> showUserInfo(@Param("shId") Integer shId, @Param("mobile") String mobile);

    Map<String, String> showCompanyInfo(@Param("shId") Integer shId, @Param("companyName") String companyName);

    List<XhyMember> getByMemberIds(@Param("memberIds") List<Long> memberIds);

    Long getExistPersonalMemberByUserId(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("branchId") Integer branchId);

    List<CompanyMemberSignUpInfo> getCompanyMembers(@Param("shId") Integer shId, @Param("branchId") Integer branchId);

    List<PersonalMemberSignUpInfo> getPersonalMembers(@Param("shId") Integer shId, @Param("branchId") Integer branchId);

    List<MemberListItem> searchMemberSimpleInfo(@Param("shId") Integer shId, @Param("keyword") String keyword, @Param("searchType") Integer searchType);

    MemberInfoVo searchMemberDetail(@Param("shId") Integer shId, @Param("memberId") Long memberId);

    Integer statMemberData(@Param("shId") Integer shId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    List<Map<String, Object>> statMemberDataList(@Param("shId") Integer shId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    XhyMember getByCompanyUser(@Param("shId") Integer shId, @Param("userId") Long userId);

    MemberOverviewVo statAllMemberShip(@Param("shId") Integer shId, @Param("year") String year,
                                       @Param("branchId") Integer branchId, @Param("jobId") Integer jobId);

    List<MemberShipJobStatDto> statAllMemberShipByJob(@Param("shId") Integer shId, @Param("year") String year,
                                                @Param("branchId") Integer branchId, @Param("jobId") Integer jobId);

    List<MemberStatVo> getBranchMemberCount(@Param("shId") Integer shId);

    List<MemberStatVo> getMemberJobStat(@Param("shId") Integer shId, @Param("memberJobStatType") Integer memberJobStatType);

    MemberOverviewVo getMemberCountWithMemberType(@Param("shId") Integer shId);

    List<MembershipStatVo> statMemberShipByJob(@Param("shId") Integer shId, @Param("year") String year, @Param("branchId") Integer branchId);

    int batchDeleteByLogical(@Param("ids") List<Long> ids);

    /**
     * 获取官网会员列表
     *
     * @param shId              商会id
     * @param memberIds
     * @param userIds
     * @param companyIds
     * @param memberType        会员类型
     * @param independentBranch
     * @param notShownJobIds
     * @return 会员列表
     */
    List<MemberListItem> getMemberListForPc(@Param("shId") Integer shId, @Param("memberIds") List<Long> memberIds,
                                            @Param("userIds") List<Long> userIds, @Param("companyIds") List<Long> companyIds,
                                            @Param("memberType") Integer memberType, @Param("regionCode") String regionCode,
                                            @Param("independentBranch") Boolean independentBranch,
                                            @Param("industryId") Integer industryId, @Param("notShownJobIds") List<Integer> notShownJobIds,
                                            @Param("hideOweFee") Boolean hideOweFee);

    List<XhyMember> getExistPersonalMemberByUserIds(@Param("shId") Integer shId, @Param("userIds") List<Long> userIds, @Param("branchId") Integer branchId);

    List<ZpUserListForMap> getUserWithBranchListForMap(@Param("bo") MemberMapSearchBo searchBo, @Param("memberIds") List<Long> memberIds, @Param("companyIds") List<Long> searchCompanyIds);

    /**
     * 单位地图
     * @param searchBo 搜索条件
     * @param memberIds 会员ID列表
     * @param searchCompanyIds 单位ID列表
     * @return 单位地图数据
     */
    List<CompanyListForMap> getCompanyListForMap(@Param("bo") CompanyMapSearchBo searchBo, @Param("memberIds") List<Long> memberIds, @Param("companyIds") List<Long> searchCompanyIds);

    /**
     * 根据类型对会员计数
     * @param shIds
     * @return
     */
    List<ChamberInfoCountDto> countMemberByType(@Param("shIds") List<Integer> shIds);

    List<MemberListItem> getMemberOffers(Integer shId, Long memberId);

    List<MemberListItem> getMemberOffersByMemberIds(Integer shId, List<Long> memberIds);

    List<StaffVo> getPersonalMembersByCompanyId(@Param("shId") Integer shId, @Param("companyId") Long companyId, @Param("keyword") String keyword);

    List<StaffVo> getStaffListWithApplyInfo(@Param("shId") Integer shId, @Param("companyId") Long companyId, @Param("keyword") String keyword);

    List<MemberListItem> getMemberName(@Param("memberIds") List<Long> memberIds);

    List<MemberListItem> getMembersByCompanyNames(@Param("shId") Integer shId, @Param("companyNames") List<String> companyNames);

    List<MemberListItem> getMembersByUserMobiles(@Param("shId") Integer shId, @Param("mobiles") List<String> mobiles);

    List<Integer> getBranchIdsByShId(@Param("shId") Integer shId);

    /**
     * 按国际代码统计单位会员数量（原始数据，在 Service 中与 zp_region_selection 匹配取 label）
     */
    List<RawInternationalCodeCountDto> getRawInternationalCodeCount(@Param("shId") Integer shId);

    /**
     * 按国际代码分页查询单位会员列表（member_type=2 单位会员）
     * internationalCode 为规范化后的国际区号，如 86、81
     */
    List<MemberListItem> getMemberListByInternationalCode(@Param("shId") Integer shId,
                                                          @Param("internationalCode") String internationalCode,
                                                          @Param("memberType") Integer memberType,
                                                          @Param("hideOweFee") Boolean hideOweFee);

    List<XhyUser> searchMemberUser(@Param("shId") Integer shId, @Param("keyword") String keyword);

    /**
     * 字段统计：先按 subjectType 收集目标会员的业务主键，避免直接驱动 xhy_form_answer 全表扫。
     * 24=会员自身id / 25=会员所属公司id / 26=会员对应用户id / 27=会员绑定用户id(经 xhy_member_user)。
     * record 列按类型区分为 id/company_id/user_id，多会员共用 company/user 时用 distinct 去重避免重复计数。
     */
    List<Long> collectMemberStatRecordIds(@Param("shId") Integer shId, @Param("memberType") Integer memberType,
                                          @Param("branchId") Integer branchId, @Param("subjectType") int subjectType);

    Integer getJobMaxSortOrder(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("jobId") Integer jobId);

    List<TKJob> getJobListWithCompany(@Param("shId") Integer shId);

    /**
     * 查询会员入会/任职/变更/退会申请流程，按申请时间倒序
     *
     * @param shId     协会 id
     * @param memberId 会员 id
     */
    List<MemberProcessListVo> getMemberProcessList(@Param("shId") Integer shId,
                                                   @Param("memberId") Long memberId);
}
