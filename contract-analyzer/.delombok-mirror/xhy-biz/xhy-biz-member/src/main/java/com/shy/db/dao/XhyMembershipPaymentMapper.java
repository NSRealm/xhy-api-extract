package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.SessionMemberFeeDto;
import com.shy.db.entity.XhyMembershipPayment;
import com.shy.db.spi.order.PaySubjectInfo;
import com.shy.db.vo.ZpMemShipNotifyList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Mapper
public interface XhyMembershipPaymentMapper extends CustomerMapper<XhyMembershipPayment> {
    List<ZpMemShipNotifyList> getMemberShipPaymentByShId(@Param("shId") Integer shId, @Param("username") String username,
                                                         @Param("branchId") Integer branchId, @Param("startTime") Date yearStartTime,
                                                         @Param("endTime") Date yearEndTime, @Param("sort") String sort,
                                                         @Param("memberType") Integer memberType, @Param("jobId") Integer jobId,
                                                         @Param("regionCode") String regionCode, @Param("isCommittee") boolean isCommittee,
                                                         @Param("memberIds") List<Long> memberIds);

    List<ZpMemShipNotifyList> getMemberShipPayListByPayYear(@Param("shId") Integer shId, @Param("username") String username,
                                                            @Param("branchId") Integer branchId, @Param("startYear") String startYear,
                                                            @Param("endYear") String endYear, @Param("memberType") Integer memberType,
                                                            @Param("jobId") Integer jobId, @Param("regionCode") String regionCode,
                                                            @Param("isCommittee") boolean isCommittee, @Param("memberIds") List<Long> memberIds);

    BigDecimal getMemFeeSumByPayYear(@Param("shId") Integer shId, @Param("startYear") String startYear,
                                     @Param("endYear") String endYear, @Param("branchId") Integer branchId,
                                     @Param("memberType") Integer memberType, @Param("jobId") Integer jobId,
                                     @Param("regionCode") String regionCode, @Param("isCommittee") boolean isCommittee,
                                     @Param("memberIds") List<Long> memberIds);

    BigDecimal getSumPaymentByPayId(@Param("payId") Integer payId);

    /** 订单加锁后当前读明细，调用方须复验租户、软删和订单关联。 */
    XhyMembershipPayment selectByIdForUpdate(@Param("id") Integer id);

    /** 当前锁读订单未删除且已生效明细，供金额编辑后在内存中核算订单合计。 */
    List<XhyMembershipPayment> selectByPayIdForUpdate(@Param("shId") Integer shId,
                                                    @Param("payId") Integer payId);

    BigDecimal getMemberShipPaymentSumByShId(@Param("shId") Integer shId, @Param("startTime") Date startTime,
                                             @Param("endTime") Date endTime, @Param("branchId") Integer branchId,
                                             @Param("memberType") Integer memberType, @Param("jobId") Integer jobId,
                                             @Param("regionCode") String regionCode, @Param("isCommittee") boolean isCommittee,
                                             @Param("memberIds") List<Long> memberIds);

    List<ZpMemShipNotifyList> getDetailListByPayId(@Param("payId") Integer payId);

    /**
     * 会费缴纳情况列表（按会员 + 缴纳明细），自 TkPayNotifyMapper 上提。
     */
    List<SessionMemberFeeDto> getPayListByDuration(@Param("shId") Integer shId, @Param("startYear") Date startYear,
                                                   @Param("endYear") Date endYear, @Param("keyword") String keyword,
                                                   @Param("branchId") Integer branchId, @Param("jobId") Integer jobId);

    /**
     * 会费缴纳统计（按会员 + 支付单），自 TkPayNotifyMapper 上提。
     */
    List<SessionMemberFeeDto> getSessionFee(@Param("shId") Integer shId, @Param("startYear") Date startYear,
                                            @Param("endYear") Date endYear, @Param("branchId") Integer branchId,
                                            @Param("jobId") Integer jobId);

    /**
     * 按支付单 id 批量回填会员/入会支付主体（会员用户名或单位名）。
     */
    List<PaySubjectInfo> getPaySubjectInfoByPayIds(@Param("payIds") List<Integer> payIds, @Param("shId") Integer shId);

    /**
     * 按会员/单位名反查匹配的支付单 id。
     */
    List<Integer> getPayIdsByMemberName(@Param("shId") Integer shId, @Param("memberName") String memberName);

    /**
     * 按会员所属分会反查匹配的支付单 id（会费列表按 xm.branch_id 过滤，自 TkPayNotifyMapper 老 SQL 上提）。
     */
    List<Integer> getPayIdsByBranch(@Param("shId") Integer shId, @Param("branchId") Integer branchId);
}
