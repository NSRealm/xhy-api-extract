package com.shy.db.service;

import com.shy.db.entity.XhyMeetingSeat;
import com.shy.db.entity.XhyMeetingSeatLayout;
import com.shy.db.vo.ReceiptSendUserVO;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 会议排座服务接口
 *
 * @author lxl
 */
public interface MeetingSeatService {

    /**
     * 初始化或更新座位布局
     *
     * @param layout 布局配置
     * @return 布局ID
     */
    Long initLayout(XhyMeetingSeatLayout layout);

    /**
     * 管理端按登录租户初始化/更新布局，避免请求体 shId 被伪造。
     *
     * @param layout 布局配置
     * @param shId 登录协会ID
     * @return 布局ID
     */
    Long initLayout(XhyMeetingSeatLayout layout, Integer shId);

    /**
     * 获取座位布局
     *
     * @param activityId 活动ID
     * @param shId 商会ID
     * @return 布局配置
     */
    XhyMeetingSeatLayout getLayout(Integer activityId, Integer shId);

    /**
     * 获取座位列表（按行列排序）
     *
     * @param activityId 活动ID
     * @param shId 商会ID
     * @return 座位列表
     */
    List<XhyMeetingSeat> getSeatList(Integer activityId, Integer shId);

    /**
     * 获取座位详情
     *
     * @param activityId 活动ID
     * @param shId 商会ID
     * @param rowNum 行号
     * @param colNum 列号
     * @return 座位信息
     */
    XhyMeetingSeat getSeat(Integer activityId, Integer shId, Integer rowNum, Integer colNum);

    /**
     * 分配座位（选人入座）
     */
    void assignSeat(Long seatId, Long actUserId);

    /**
     * 管理端按登录租户分配座位，先校验座位归属。
     */
    void assignSeat(Long seatId, Long actUserId, Integer shId);

    /**
     * 移动座位（从A座位移动到B座位）
     */
    void moveSeat(Long fromSeatId, Long toSeatId);

    /**
     * 管理端按登录租户移动座位，先校验两个座位归属。
     */
    void moveSeat(Long fromSeatId, Long toSeatId, Integer shId);

    /**
     * 交换座位（两个座位都有人）
     */
    void swapSeat(Long fromSeatId, Long toSeatId);

    /**
     * 管理端按登录租户交换座位，先校验两个座位归属。
     */
    void swapSeat(Long fromSeatId, Long toSeatId, Integer shId);

    /**
     * 清空座位
     */
    void clearSeat(Long id);

    /**
     * 管理端按登录租户清空座位，先校验座位归属。
     */
    void clearSeat(Long id, Integer shId);

    /**
     * 获取排座统计信息
     *
     * @param activityId 活动ID
     * @param shId 商会ID
     * @return 统计信息（总座位数、已排座数等）
     */
    Map<String, Object> getSeatStatistics(Integer activityId, Integer shId);

    /**
     * 宾客列表（未排座，可分页）
     *
     * @param jobId 会员等级 id，为空表示不按会员等级筛选
     */
    Object getCustomerList(Integer activityId, Integer shId, Integer page, Integer size, String username,
                           Integer sortType, Integer sortFiled, Integer jobId);

    List<ReceiptSendUserVO> getUsersToNotice(Integer activityId, Integer shId);

    List<Long> getUserIdsToNotice(Integer activityId, Integer shId);

    XhyMeetingSeat getSeatByActUserId(Long actUserId);

    /**
     * 按布局座号规则格式化展示座位（如 8排25号）
     */
    String formatMeetingSeatLabel(Integer shId, Integer activityId, XhyMeetingSeat seat);

    String export(Integer activityId, Integer shId);

    /**
     * 根据报名用户id批量清空座位（取消报名/删除报名时调用）
     *
     * @param actUserIds 报名用户id列表（xhy_sign_up_user.id）
     */
    void clearSeatByActUserIds(List<Long> actUserIds);

    /**
     * 设置座位禁止/解禁排座
     *
     * @param id 座位ID
     * @param disabled 是否禁止排座
     */
    void setSeatDisabled(Long id, Boolean disabled);

    /**
     * 管理端按登录租户设置座位禁止/解禁排座，先校验座位归属。
     */
    void setSeatDisabled(Long id, Boolean disabled, Integer shId);

    /**
     * 设置签到自动排座锚点（须为空且未禁用的座位）
     */
    void setCheckInAnchor(Integer shId, Integer activityId, Integer rowNum, Integer colNum);

    /**
     * 清除签到自动排座锚点
     */
    void clearCheckInAnchor(Integer shId, Integer activityId);

    /**
     * 签到成功后自动排座（未设锚点或用户已有座时不处理）
     */
    void autoAssignOnCheckIn(Integer shId, Integer activityId, Long actUserId);
}
