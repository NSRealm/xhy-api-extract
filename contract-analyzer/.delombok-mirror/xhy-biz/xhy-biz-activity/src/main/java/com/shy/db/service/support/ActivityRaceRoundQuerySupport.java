package com.shy.db.service.support;

import com.shy.db.dao.XhyActivityRoundInfoMapper;
import com.shy.db.dao.XhyActivityRoundTableMapper;
import com.shy.db.dao.XhyActivityRoundTableUserMapper;
import com.shy.db.entity.XhyActivityRoundInfo;
import com.shy.db.entity.XhyActivityRoundTable;
import com.shy.db.entity.XhyActivityRoundTableUser;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 赛事轮次只读查询支撑（xhy_activity_round_info / xhy_activity_round_table / xhy_activity_round_table_user）：
 * 只依赖 3 个 mapper，不注入任何 Service。
 * <p>
 * 原先 ActivityRaceRoundReadSpi 的实现委托胖服务 XhyActivityRaceRoundService，而该服务反向依赖
 * SignUpInfoService / SignUpUserService（报名域），与报名模块互注形成 Bean 环；下沉到本支撑类后，
 * 读 SPI 直接用它（与 CompanyReadSpiImpl 的 mapper-only 范式一致），服务侧保留签名转发
 * （xhy Bean 循环依赖治理 #4049）。
 */
@Component
public class ActivityRaceRoundQuerySupport {

    @Autowired
    private XhyActivityRoundInfoMapper roundInfoMapper;
    @Autowired
    private XhyActivityRoundTableMapper roundTableMapper;
    @Autowired
    private XhyActivityRoundTableUserMapper roundTableUserMapper;

    /**
     * 查活动分组下的对阵用户：轮次 → 排桌 → 对阵用户逐级查，userIds 非空时按指定用户过滤
     */
    public List<XhyActivityRoundTableUser> getActivityMatchTableUserList(Integer shId, Integer activityId, Long groupId,
                                                                        List<Long> userIds) {
        if (shId == null || activityId == null || groupId == null) {
            return new ArrayList<>();
        }
        // 根据活动和分组查询轮次列表
        List<XhyActivityRoundInfo> roundList = getRoundList(shId, activityId, groupId);
        if (roundList == null || roundList.isEmpty()) {
            return new ArrayList<>();
        }
        // 收集轮次id
        List<Long> roundIds = roundList.stream().map(XhyActivityRoundInfo::getId).collect(Collectors.toList());
        // 查询这些轮次的排桌信息
        List<XhyActivityRoundTable> tableList = getTableListByRoundId(shId, roundIds);
        if (tableList == null || tableList.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> tableIds = tableList.stream().map(XhyActivityRoundTable::getId).collect(Collectors.toList());
        // 根据排桌id 查询对阵用户记录
        List<XhyActivityRoundTableUser> tableUserList = getActivityRoundTableUserList(shId, tableIds);
        if (tableUserList == null || tableUserList.isEmpty()) {
            return new ArrayList<>();
        }
        // 如果携带了指定用户id 就用这些用户id过滤
        if (userIds != null && userIds.size() > 0) {
            tableUserList = tableUserList.stream()
                    .filter(e -> userIds.contains(e.getUserId()))
                    .collect(Collectors.toList());
        }

        return tableUserList;
    }

    /**
     * 查活动分组下的轮次
     */
    public List<XhyActivityRoundInfo> getRoundList(Integer shId, Integer activityId, Long groupId) {
        ZPExample example = new ZPExample(XhyActivityRoundInfo.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andEqualTo("activityId", activityId)
                .andEqualTo("groupId", groupId);
        return roundInfoMapper.selectByExample(example);
    }

    /**
     * 按轮次批量查排桌
     */
    public List<XhyActivityRoundTable> getTableListByRoundId(Integer shId, List<Long> roundIds) {
        if (shId == null || roundIds == null || roundIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyActivityRoundTable.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("roundId", roundIds);
        return roundTableMapper.selectByExample(example);
    }

    /**
     * 按排桌批量查对阵用户
     */
    public List<XhyActivityRoundTableUser> getActivityRoundTableUserList(Integer shId, List<Long> tableIds) {
        if (shId == null || tableIds == null || tableIds.isEmpty()) {
            return new ArrayList<>();
        }

        ZPExample example = new ZPExample(XhyActivityRoundTableUser.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("tableId", tableIds);
        return roundTableUserMapper.selectByExample(example);
    }
}
