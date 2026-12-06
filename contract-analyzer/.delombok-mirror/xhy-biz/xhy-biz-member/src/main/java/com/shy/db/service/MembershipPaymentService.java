package com.shy.db.service;

import com.shy.db.dto.AdminMembershipPaymentAddDto;
import com.shy.db.dto.AdminMembershipPaymentUpdateDto;
import com.shy.db.dto.MemberFeePaymentPlan;
import com.shy.db.dto.PayNotifyImportDto;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMembershipPayment;
import com.shy.db.vo.ZpMemShipNotifyList;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 会费缴纳api
 * @createTime 2023年12月25日 12:08:00
 */
public interface MembershipPaymentService {

    /**
     * 会费缴纳列表
     * @param dateType 日期类型 1：缴费日期（取startTime和endTime） 2：会费日期（取startYear、endYear，含首尾）
     * @param userId
     * @return
     */
    Map<String, Object> memberShipList(Integer shId, Integer page, Integer limit, String username, Integer branchId,
                                       Date startTime, Date endTime, Integer dateType, Integer memberType,
                                       Integer startYear, Integer endYear, Integer jobId, Long userId, List<Integer> tagIds);

    /**
     * 导出会员缴费信息
     * @return
     */
    String exportRecordList(Integer shId, Integer branchId, Integer startYear, Integer endYear, Date startTime, Date endTime,
                            String sort, Integer dateType, Integer memberType, Integer jobId, Long userId, List<Integer> tagIds);

    String exportExpiredListNew(Integer shId, Integer branchId, Long userId);

    Map<String, Object> importRecordList(Integer shId, MultipartFile file, Integer branchId) throws IOException;

    void update(XhyMembershipPayment payment);

    void add(XhyMembershipPayment payment);

    Map<String, Object> getRecordByMemberId(Integer shId, Long memberId, Integer page, Integer size);

    Map<Integer, TKJob> getJobMap(List<XhyMembershipPayment> payments);

    void batchInsert(Integer shId, List<PayNotifyImportDto> list);


    XhyMembershipPayment getOneByPayId(Integer payId);

    List<XhyMembershipPayment> getListByPayId(Integer payId);

    /**
     * 按 payId 批量查询会费缴纳明细（未删除）
     */
    List<XhyMembershipPayment> getListByPayIds(List<Integer> payIds);

    void batchUpdate(List<XhyMembershipPayment> paymentList);

    List<MemberFeePaymentPlan> getAdminPaymentOptions(Integer shId, Long memberId);

    void addByAdmin(AdminMembershipPaymentAddDto payment);

    void updateByAdmin(AdminMembershipPaymentUpdateDto payment);

    void delete(Integer shId, Integer membershipId);

    /**
     * 按 payId 批量逻辑删除会费缴纳记录。
     * 仅删除该 payId 下未删除的缴费记录，不联动订单；不得用于退款。
     * 方法幂等：无可删记录直接返回。
     */
    void logicDeleteByPayId(Integer payId);

    Boolean checkPaymentYear(Integer shId, Long memberId, String year);

    /**
     * 是否存在覆盖该年 12-31 的未删除缴费记录。
     * @param effective true 已生效 / false 未生效 / null 不限
     */
    Boolean existsPaymentCoveringYear(Integer shId, Long memberId, String year, Boolean effective);

    /**
     * 覆盖该年且订单仍在处理中（对公待审/未到账/已支付未生效）。
     * 不含微信待支付(-2)、驳回(-4)、已退款、已删订单。
     */
    Boolean getInFlightPaymentCoveringYear(Integer shId, Long memberId, String year);

    /**
     * 从未生效缴费中筛出仍在处理中的记录，口径同 {@link #getInFlightPaymentCoveringYear}。
     */
    List<XhyMembershipPayment> findInFlightUneffectivePayments(List<XhyMembershipPayment> payments);

    List<XhyMembershipPayment> findByMemberId(Integer shId, List<Long> memberIds, Boolean effective);

    List<ZpMemShipNotifyList> getDetailListByPayId(Integer payId);

}
