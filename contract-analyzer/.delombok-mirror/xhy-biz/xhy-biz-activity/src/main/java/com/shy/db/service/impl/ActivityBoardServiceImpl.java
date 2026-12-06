package com.shy.db.service.impl;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.exception.BizException;
import com.shy.db.dao.XhySignUpFeeMapper;
import com.shy.db.dao.XhySignUpRequestMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.XhySignUpFee;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.service.ActivityBoardService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivityBoardAttendeeVo;
import com.shy.db.vo.ActivityBoardPayOrderVo;
import com.shy.db.vo.ActivityBoardPayVo;
import com.shy.db.vo.ActivityBoardSignUpVo;
import com.shy.db.vo.BoardItemVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 活动看板服务实现
 * <p>报名请求、报名缴费走 {@link XhySignUpRequestMapper}（缴费关联 {@code zp_pay_notify}）；
 * 参会人员走 {@link XhySignUpUserMapper}；均按 {@code xhy_sign_up_info.id}（suId）限定活动报名范围。</p>
 *
 * @author xhy
 */
@Service
public class ActivityBoardServiceImpl implements ActivityBoardService {

    private static final Set<String> BOARD_PAY_PRESETS = new HashSet<>(Arrays.asList(
            "total", "success", "cancel", "else", "invoiced", "toInvoice"
    ));

    @Autowired
    private XhySignUpRequestMapper signUpRequestMapper;

    @Autowired
    private SignUpInfoService signUpInfoService;

    @Autowired
    private XhySignUpFeeMapper signUpFeeMapper;

    @Autowired
    private XhySignUpUserMapper signUpUserMapper;

    @Override
    public ActivityBoardSignUpVo getSignUpBoard(Integer shId, Integer activityId) {
        XhySignUpInfo signUpInfo = requireSignUpInfo(shId, activityId);
        Long suId = signUpInfo.getId();

        // 1. 报名请求表聚合（一次查询）+ 放弃报名单独查询（浏览无报名，避免与主统计写在同一超大 SQL）
        ActivityBoardSignUpVo vo = signUpRequestMapper.getBoardSignUpCount(shId, suId);
        if (vo == null) {
            vo = new ActivityBoardSignUpVo();
        }
        Integer abandon = signUpRequestMapper.countBoardSignUpAbandonView(shId, activityId, suId);
        vo.setAbandonCount(abandon != null ? abandon : 0);

        // 2. 渠道来源、报名方式分布
        List<BoardItemVo> sourceList = signUpRequestMapper.getBoardSignUpSource(shId, suId);
        List<BoardItemVo> wayList = signUpRequestMapper.getBoardSignUpWay(shId, suId);
        vo.setSourceList(sourceList != null ? sourceList : Collections.emptyList());
        vo.setSignUpWayList(wayList != null ? wayList : Collections.emptyList());

        // 3. 成功/已取消人数：与参会者列表「报名成功」「报名取消」口径一致
        Integer successUserCount = signUpRequestMapper.countBoardSignUpSuccessUserCount(shId, suId);
        Integer cancelUserCount = signUpRequestMapper.countBoardSignUpCancelUserCount(shId, suId);
        vo.setSuccessUserCount(successUserCount != null ? successUserCount : 0);
        vo.setCancelUserCount(cancelUserCount != null ? cancelUserCount : 0);

        // 4. 是否开启缴费：报名配置下存在有效费用即视为开启
        vo.setHasPay(hasActivityPayFee(shId, suId));

        return vo;
    }

    @Override
    public ActivityBoardPayVo getPayBoard(Integer shId, Integer activityId) {
        XhySignUpInfo signUpInfo = requireSignUpInfo(shId, activityId);
        Long suId = signUpInfo.getId();

        ActivityBoardPayVo vo = signUpRequestMapper.getBoardPaySummary(shId, suId);
        if (vo == null) {
            vo = new ActivityBoardPayVo();
        }
        List<BoardItemVo> typeCount = signUpRequestMapper.getBoardPayTypeCount(shId, suId);
        List<BoardItemVo> typeAmount = signUpRequestMapper.getBoardPayTypeAmount(shId, suId);
        vo.setPayTypeCountList(typeCount != null ? typeCount : Collections.emptyList());
        vo.setPayTypeAmountList(typeAmount != null ? typeAmount : Collections.emptyList());
        return vo;
    }

    @Override
    public ActivityBoardAttendeeVo getAttendeeBoard(Integer shId, Integer activityId) {
        XhySignUpInfo signUpInfo = requireSignUpInfo(shId, activityId);
        Long suId = signUpInfo.getId();

        ActivityBoardAttendeeVo vo = signUpUserMapper.getBoardAttendeeStats(shId, suId);
        if (vo == null) {
            vo = new ActivityBoardAttendeeVo();
        }
        List<BoardItemVo> memberPie = signUpUserMapper.getBoardAttendeeMemberPie(shId, suId);
        vo.setMemberList(memberPie != null ? memberPie : Collections.emptyList());
        return vo;
    }

    @Override
    public Map<String, Object> getPayOrderList(Integer shId, Integer activityId, String boardPayPreset,
                                               String keyword, Integer page, Integer size) {
        XhySignUpInfo signUpInfo = requireSignUpInfo(shId, activityId);
        String preset = StrUtil.blankToDefault(boardPayPreset, "total");
        if (!BOARD_PAY_PRESETS.contains(preset)) {
            throw new BizException("无效的订单筛选类型");
        }
        String kw = StrUtil.trimToNull(keyword);
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;

        PageHelper.startPage(pageNum, pageSize);
        List<ActivityBoardPayOrderVo> list = signUpRequestMapper.getBoardPayOrderList(
                shId, signUpInfo.getId(), preset, kw);
        PageInfo<ActivityBoardPayOrderVo> pageInfo = new PageInfo<>(list);

        // 汇总与列表同筛选条件（需在 PageHelper 列表查询之后，避免被分页影响）
        Map<String, Object> statMap = signUpRequestMapper.getBoardPayOrderStat(
                shId, signUpInfo.getId(), preset, kw);

        Map<String, Object> result = new HashMap<>(5);
        result.put("list", list);
        result.put("total", pageInfo.getTotal());
        if (statMap != null && !statMap.isEmpty()) {
            result.put("payCount", statMap.getOrDefault("payCount", 0));
            result.put("totalFee", statMap.getOrDefault("totalFee", 0));
            result.put("refundFee", statMap.getOrDefault("refundFee", 0));
        } else {
            result.put("payCount", 0);
            result.put("totalFee", 0);
            result.put("refundFee", 0);
        }
        return result;
    }

    /**
     * 解析活动对应的报名配置，不存在则抛出业务异常
     */
    private XhySignUpInfo requireSignUpInfo(Integer shId, Integer activityId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        if (signUpInfo == null) {
            throw new BizException("未找到活动对应的报名配置");
        }
        return signUpInfo;
    }

    /**
     * 是否开启缴费：该报名配置下存在至少一条未删除的 {@link XhySignUpFee}
     *
     * @param shId 协会 id
     * @param suId 报名信息 id
     */
    private boolean hasActivityPayFee(Integer shId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpFee.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("suId", suId)
                .andEqualTo("deleted", 0);
        return signUpFeeMapper.selectCountByExample(example) > 0;
    }

}
