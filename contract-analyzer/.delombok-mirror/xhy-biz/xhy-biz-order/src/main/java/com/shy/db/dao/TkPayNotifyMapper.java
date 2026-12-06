package com.shy.db.dao;

import com.shy.db.bo.OrderSearchBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.vo.ZpMemShipRecordByWxPay;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface TkPayNotifyMapper extends CustomerMapper<TkPayNotify> {

    List<ZpMemShipRecordByWxPay> selectWxPayList(@Param("shId") Integer shId, @Param("startTime") Date startTime,
                                                 @Param("endTime") Date endTime, @Param("orderType") Integer orderType, @Param("payType") Integer payType,
                                                 @Param("subjectId") Long subjectId, @Param("branchId") Integer branchId, @Param("flowType") Integer flowType);

    Map<String, Object> statWxPayAmount(@Param("shId") Integer shId, @Param("startTime") Date startTime,
                                        @Param("endTime") Date endTime, @Param("orderType") Integer orderType, @Param("payType") Integer payType,
                                        @Param("subjectId") Long subjectId, @Param("branchId") Integer branchId, @Param("flowType") Integer flowType);

    BigDecimal getTotalFee(@Param("shId") Integer shId, @Param("orderType") int orderType, @Param("orderSn") Long orderSn);

    Map<String, Object> signUpPayStat(@Param("searchBo") OrderSearchBo searchBo);

    List<TkPayNotify> getPayOrders(@Param("searchBo") OrderSearchBo searchBo);

    void updateTotalFee(@Param("id") Integer id, @Param("payment") BigDecimal payment);

    BigDecimal statFeeData(@Param("shId") Integer shId, @Param("startDate") String startDate, @Param("endDate") String endDate,
                           @Param("payType") Integer payType);

    List<Map<String, Object>> statFeeDataList(@Param("shId") Integer shId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    List<TkPayNotify> getOfflinePaysWithoutPaySubject(@Param("shId") Integer shId, @Param("payStatus") Integer payStatus,
                                                      @Param("startTime") Date startTime, @Param("endTime") Date endTime,
                                                      @Param("orderType") Integer orderType, @Param("userIds") List<Long> userIds,
                                                      @Param("branchId") Integer branchId, @Param("subjectId") Long subjectId,
                                                      @Param("payOrder") Integer payOrder, @Param("payType") Integer payType,
                                                      @Param("payIds") List<Integer> payIds);

    List<TkPayNotify> getMemberPayOrderList(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("memberId") Long memberId);

    List<TkPayNotify> getNotifyListByUser(@Param("shId") Integer shId,
                                          @Param("userId") Long userId,
                                          @Param("memberId") Long memberId,
                                          @Param("notifyId") Integer notifyId,
                                          @Param("needInvoice") Boolean needInvoice);

    /**
     * 按主键加行锁读取支付单（{@code SELECT ... FOR UPDATE}）。
     * <p>
     * 用于「取消报名」与「确认到账」这类需要先读后写同一张支付单的事务：普通主键查询不加锁，
     * 两个事务会各自读到旧值再先后覆盖，出现「订单已删却又是已到账」的交叉状态。
     */
    TkPayNotify selectByIdForUpdate(@Param("id") Integer id);

    /**
     * 驳回对公转账申请（仅当订单未到账时生效），返回受影响行数。
     * <p>
     * 用条件更新而不是先查后写，保证已到账订单不会被并发驳回成「未到账」；
     * 调用方按 0 行判定为「订单已到账，不能驳回」。
     */
    int rejectIfNotPaid(@Param("id") Integer id, @Param("tips") String tips, @Param("note") String note);
}
