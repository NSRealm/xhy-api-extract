package com.shy.open.thirdPlatform.dto.activity;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 活动轮次信息传输类
 */
public class ActivityRoundInfoDto {
    /**
     * 体育赛事活动id
     */
    @NotNull(message = "赛事活动id不能为空！")
    private Integer activityId;
    /**
     * 组别id
     */
    @NotNull(message = "分组id不能为空！")
    private Long groupId;
    /**
     * 轮次
     */
    @NotNull(message = "轮次不能为空！")
    private Integer roundNum;
    /**
     * 该轮次的排桌信息
     */
    @NotNull(message = "排桌不能为空！")
    private List<TableInfo> tableList;

    /**
     * 体育赛事活动id
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 组别id
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 轮次
     */
    public void setRoundNum(final Integer roundNum) {
        this.roundNum = roundNum;
    }

    /**
     * 该轮次的排桌信息
     */
    public void setTableList(final List<TableInfo> tableList) {
        this.tableList = tableList;
    }

    /**
     * 体育赛事活动id
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 组别id
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 轮次
     */
    public Integer getRoundNum() {
        return this.roundNum;
    }

    /**
     * 该轮次的排桌信息
     */
    public List<TableInfo> getTableList() {
        return this.tableList;
    }
}
