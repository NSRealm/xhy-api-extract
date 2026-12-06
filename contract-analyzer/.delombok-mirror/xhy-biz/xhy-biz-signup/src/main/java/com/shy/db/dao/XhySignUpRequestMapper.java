package com.shy.db.dao;

import com.shy.db.bo.ActivityFeeAuditingExportBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.vo.ActivityBoardPayOrderVo;
import com.shy.db.vo.ActivityBoardPayVo;
import com.shy.db.vo.ActivityBoardSignUpVo;
import com.shy.db.vo.BoardItemVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface XhySignUpRequestMapper extends CustomerMapper<XhySignUpRequest> {

    /**
     * 取消报名事务内按主键加行锁，串行化重复/并发取消，避免重复扣减 buyNum 和恢复表单计数。
     */
    XhySignUpRequest selectByIdForUpdate(@Param("requestId") Long requestId);

    List<ActivityFeeAuditingExportBo> getActivityAuditing(@Param("shId") Integer shId,
                                                           @Param("suId") Long suId,
                                                           @Param("userIds") List<Long> userIds,
                                                           @Param("auditStatus") Integer auditStatus,
                                                           @Param("type") Integer type,
                                                           @Param("requestIds") List<Long> requestIds,
                                                           @Param("feeId") Long feeId);

    List<XhySignUpRequest> getRequestByCodeIds(@Param("shId") Integer shId, @Param("codeIds") List<Long> disCodeIds);

    int getRequestAuditCountByShId(@Param("shId") Integer shId);

    /**
     * 活动看板 - 报名请求各状态计数（不含放弃报名；放弃请见 {@link #countBoardSignUpAbandonView}）
     * <p>其中 {@code auditingCount} 与 {@link #getActivityAuditing} 在 {@code auditStatus = 0}（待审核）下的过滤及
     * having 一致；{@code pendingPayCount} 与 {@code auditStatus = -3}（待支付）口径一致；
     * {@code successCount}、{@code cancelCount} 为报名请求条数；人数请用
     * {@link #countBoardSignUpSuccessUserCount}、{@link #countBoardSignUpCancelUserCount}。</p>
     *
     * @param shId 协会 id
     * @param suId 活动关联的报名信息 id
     * @return auditing / success / cancel / pendingPay 等计数
     */
    ActivityBoardSignUpVo getBoardSignUpCount(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 成功人数（与参会者列表「报名成功」/应到一致：registration_status in (1,6)）
     */
    Integer countBoardSignUpSuccessUserCount(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 已取消人数（与参会者列表「报名状态=报名取消」一致：registration_status=0，含部分取消）
     */
    Integer countBoardSignUpCancelUserCount(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 意向/放弃报名人数（与浏览列表 {@code getViewListExcludeSignedUp} 口径一致：
     * user_id&gt;0、views&gt;0、该活动下无报名请求；按 user_id 去重）
     *
     * @param shId       协会 id
     * @param activityId 活动 id，对应 zp_article_interactive.article_id / sign_up_info.subject_id
     * @param suId       报名信息 id（保留入参兼容调用方，排除已报名改按 subject_id 关联）
     * @return 去重用户数
     */
    Integer countBoardSignUpAbandonView(@Param("shId") Integer shId, @Param("activityId") Integer activityId,
                                        @Param("suId") Long suId);

    /**
     * 活动看板 - 渠道来源分布（按报名人计数；渠道名与列表 {@code setChannelSource} 同源：
     * 分销码取分销单位名，其次分享人姓名，无渠道归「直接报名」）
     *
     * @param shId 协会 id
     * @param suId 活动关联的报名信息 id
     * @return 分组列表（按数量倒序）
     */
    List<BoardItemVo> getBoardSignUpSource(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 报名方式分布（按报名人计数，判据 xhy_sign_up_user.registration_id）
     *
     * @param shId 协会 id
     * @param suId 活动关联的报名信息 id
     * @return 分组列表（自报名 / 他人代报名 / 秘书处代报名 / 赠票报名）
     */
    List<BoardItemVo> getBoardSignUpWay(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 报名缴费汇总（关联报名请求与活动订单 zp_pay_notify）
     */
    ActivityBoardPayVo getBoardPaySummary(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 支付方式订单数（仅统计支付成功）
     */
    List<BoardItemVo> getBoardPayTypeCount(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 支付方式金额（仅统计支付成功，单位元）
     */
    List<BoardItemVo> getBoardPayTypeAmount(@Param("shId") Integer shId, @Param("suId") Long suId);

    /**
     * 活动看板 - 报名缴费订单明细（与 getBoardPaySummary 同源条件，按 boardPayPreset 筛选）
     *
     * @param boardPayPreset total|success|cancel|else|invoiced|toInvoice
     * @param keyword        可选，匹配支付人姓名/手机/单位
     */
    List<ActivityBoardPayOrderVo> getBoardPayOrderList(@Param("shId") Integer shId,
                                                      @Param("suId") Long suId,
                                                      @Param("boardPayPreset") String boardPayPreset,
                                                      @Param("keyword") String keyword);

    /**
     * 活动看板 - 缴费订单汇总（与 {@link #getBoardPayOrderList} 同筛选条件）
     *
     * @return payCount / totalFee（实付=总额-退款） / refundFee
     */
    Map<String, Object> getBoardPayOrderStat(@Param("shId") Integer shId,
                                             @Param("suId") Long suId,
                                             @Param("boardPayPreset") String boardPayPreset,
                                             @Param("keyword") String keyword);
}
