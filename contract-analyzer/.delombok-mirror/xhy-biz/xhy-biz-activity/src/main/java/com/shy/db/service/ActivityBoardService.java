package com.shy.db.service;

import com.shy.db.vo.ActivityBoardAttendeeVo;
import com.shy.db.vo.ActivityBoardPayOrderVo;
import com.shy.db.vo.ActivityBoardPayVo;
import com.shy.db.vo.ActivityBoardSignUpVo;

import java.util.Map;

/**
 * 活动看板服务
 * <p>为活动列表「活动看板」弹窗提供三个 tab 的统计数据：报名请求、报名缴费、参会人员</p>
 *
 * @author xhy
 */
public interface ActivityBoardService {

    /**
     * 查询"报名请求" tab 数据
     *
     * @param shId       协会 id
     * @param activityId 活动 id
     * @return 报名请求统计 VO（含 hasPay 标识，供前端控制是否显示缴费 tab）
     */
    ActivityBoardSignUpVo getSignUpBoard(Integer shId, Integer activityId);

    /**
     * 查询"报名缴费" tab 数据（关联报名请求订单 zp_pay_notify，order_type=活动报名）
     *
     * @param shId       协会 id
     * @param activityId 活动 id
     */
    ActivityBoardPayVo getPayBoard(Integer shId, Integer activityId);

    /**
     * 查询"参会人员" tab 数据（xhy_sign_up_user 统计）
     *
     * @param shId       协会 id
     * @param activityId 活动 id
     */
    ActivityBoardAttendeeVo getAttendeeBoard(Integer shId, Integer activityId);

    /**
     * 活动看板 - 报名缴费订单明细列表（与看板统计同口径，分页）
     *
     * @param boardPayPreset total|success|cancel|else|invoiced|toInvoice
     * @param keyword        可选，支付人姓名/手机/单位/订单号
     * @return list + total + payCount + totalFee + refundFee
     */
    Map<String, Object> getPayOrderList(Integer shId, Integer activityId, String boardPayPreset,
                                        String keyword, Integer page, Integer size);
}
