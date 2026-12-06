package com.shy.db.service;

import com.shy.common.bo.MemberFeePriceConfig;
import com.shy.db.dto.MemberFeePaymentPlan;
import com.shy.db.dto.MemberShipJobStatDto;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.vo.DefaultMemberFeePayYearsVo;
import com.shy.db.vo.MemberFeeBackPayInfoVo;
import com.shy.db.vo.ZpMyJobMemShipList;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员会费计算与统计（member 域）。
 */
public interface MemberFeeService {

    BigDecimal getTotalFeeByMemberIds(List<Long> memberIds);

    BigDecimal getMembershipFeeByMemberId(XhyMember member);

    BigDecimal getMembershipFeeByMemberId(XhyMember member, TKJob job);

    BigDecimal getMembershipFeeByMemberApply(XhyMemberApply memberApply, TKJob job);

    BigDecimal getMembershipPayFeeByMember(XhyMember member, TKJob job, Integer payYear, boolean jobChanged);

    BigDecimal getMembershipPayFeeByMember(XhyMember member, TKJob job, Integer payYear, boolean jobChanged,
                                            XhyGlobalConfig chamberSetting);

    BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear);

    BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear,
                                           XhyGlobalConfig chamberSetting);

    BigDecimal getEffectiveAnnualStandardPrice(XhyMember member, TKJob job);

    BigDecimal getEffectiveAnnualStandardPrice(XhyMemberApply memberApply, TKJob job);

    /**
     * 获取职务终身标准价；未配置可售终身套餐时返回 null。
     */
    BigDecimal getJobLifetimeStandardPrice(TKJob job);

    Date getJobExpireTime(Date startTime, Integer payYear, TKJob job);

    Date getJobExpireTime(Date startTime, Integer payYear, XhyGlobalConfig chamberSetting, TKJob job);

    Date getJobExpireTime(Date startTime, Integer payYear, String memberFeeTermType,
                          XhyGlobalConfig chamberSetting, TKJob job);

    boolean hasV2MemberFeePriceConfig(TKJob job);

    boolean hasV2CustomMemberFeePriceConfig(XhyMember member);

    MemberFeePriceConfig.PriceOption validateMemberFeePriceOption(XhyMemberApply memberApply, TKJob job,
                                                                   XhyGlobalConfig chamberSetting,
                                                                   Integer memberModel, String optionKey,
                                                                   BigDecimal fee);

    /** 按入会申请的折扣和可选套餐规则取价，供下单校验及缴费公函共用。 */
    MemberFeePriceConfig.PriceOption findMemberFeePriceOption(XhyMemberApply memberApply, TKJob job,
                                                               XhyGlobalConfig chamberSetting,
                                                               Integer memberModel, String optionKey);

    MemberFeePaymentPlan resolveMemberFeePaymentPlan(XhyMember member, TKJob job,
                                                      XhyGlobalConfig chamberSetting, String optionKey);

    MemberFeePaymentPlan resolveMemberFeePaymentPlan(XhyMember member, TKJob job,
                                                      XhyGlobalConfig chamberSetting, String optionKey,
                                                      boolean jobChanged);

    List<MemberFeePaymentPlan> getMemberFeePaymentPlans(XhyMember member, TKJob job,
                                                         XhyGlobalConfig chamberSetting);

    List<MemberFeePaymentPlan> getMemberFeePaymentPlans(XhyMember member, TKJob job,
                                                         XhyGlobalConfig chamberSetting,
                                                         boolean jobChanged);

    void attachJobChangeMemberFeePriceOptions(XhyMember member, TKJob job,
                                               XhyGlobalConfig chamberSetting);

    void attachApplyMemberFeePriceOptions(XhyMemberApply memberApply, TKJob job);

    Map<String, Object> memberShipStatusList(Integer shId, Boolean payed, String year, Integer page, Integer size, String keyword, Integer branchId, Integer jobId);

    Map<String, Object> statMemberFee(Integer shId, String year, Integer branchId, Integer jobId);

    List<Long> getOweFeeMembersByCompanyIds(Integer shId, List<Long> companyIds);

    List<Long> getOweFeeMembersByUserIds(Integer shId, List<Long> userIds);

    boolean checkOweFee(Integer shId, Long userId, Long companyId);

    List<MemberShipJobStatDto> statMemberFeeByJob(Integer shId, Integer branchId, String year, Integer jobId);

    void updateCustomFee(Integer shId, Long memberId, BigDecimal customFee, String customFeePriceConfig);

    void updatePayedTo(Integer shId, Long memberId, Date payedTo);

    void batchUpdatePayedTo(Integer shId, List<Long> memberIds, Date payedTo);

    void updateExpireTime(Integer shId, List<Long> memberIds, Date expireTime);

    void updateMemberPayedToAndExpireTime(Long memberId, Date endTime, Date effectiveTime);

    void updateMemberBranchId(Long memberId, Integer branchId);

    /**
     * 会籍详情（含会费、结余、展示名等展示字段）。
     */
    ZpMyJobMemShipList buildJobMembershipDetail(Long memberId, Integer shId);

    /**
     * 会费缴纳默认年数（1–50）及任职机构当前届截止时间。
     * 默认年数：不满足「按年可选时长且非只缴本年且按年缴费」等条件时为 1；
     * 满足时按在任任职所属分支机构当前届截止时间的最长值自已缴费至起算年数。
     */
    DefaultMemberFeePayYearsVo getDefaultMemberFeePayYears(Long memberId, Integer shId);

    /**
     * 自然年往年会费：本届历史年份已缴/处理中/未缴及 1 年金额。
     */
    MemberFeeBackPayInfoVo getBackPayInfo(Integer shId, Long memberId);

    /**
     * 往年会费下单校验：准入、年份白名单、金额、职务、待处理记录。
     */
    void validateBackPayOrder(XhyMember member, Integer jobId, Integer backPayYear,
                              BigDecimal fee, String memberFeeOptionKey);
}
