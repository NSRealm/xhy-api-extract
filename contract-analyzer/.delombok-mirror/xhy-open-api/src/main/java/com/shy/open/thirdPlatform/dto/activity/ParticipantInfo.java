package com.shy.open.thirdPlatform.dto.activity;

import com.shy.db.dto.ExtraRaceResultField;
import java.util.List;

/**
 * 选手信息类
 */
public class ParticipantInfo {
    /**
     * 人员编号
     */
    private Integer userNo;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 人员姓名
     */
    private String name;
    /**
     * 队伍名称
     */
    private String team;
    /**
     * 分数
     */
    private Integer point;
    /**
     * 是否先手
     */
    private Boolean startFirst;
    /**
     * 排名
     */
    private Integer rankNum;
    /**
     * 比赛结果的额外字段json
     */
    private List<ExtraRaceResultField> extraRaceResultFieldList;

    /**
     * 人员编号
     */
    public void setUserNo(final Integer userNo) {
        this.userNo = userNo;
    }

    /**
     * 用户id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 人员姓名
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 队伍名称
     */
    public void setTeam(final String team) {
        this.team = team;
    }

    /**
     * 分数
     */
    public void setPoint(final Integer point) {
        this.point = point;
    }

    /**
     * 是否先手
     */
    public void setStartFirst(final Boolean startFirst) {
        this.startFirst = startFirst;
    }

    /**
     * 排名
     */
    public void setRankNum(final Integer rankNum) {
        this.rankNum = rankNum;
    }

    /**
     * 比赛结果的额外字段json
     */
    public void setExtraRaceResultFieldList(final List<ExtraRaceResultField> extraRaceResultFieldList) {
        this.extraRaceResultFieldList = extraRaceResultFieldList;
    }

    /**
     * 人员编号
     */
    public Integer getUserNo() {
        return this.userNo;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 人员姓名
     */
    public String getName() {
        return this.name;
    }

    /**
     * 队伍名称
     */
    public String getTeam() {
        return this.team;
    }

    /**
     * 分数
     */
    public Integer getPoint() {
        return this.point;
    }

    /**
     * 是否先手
     */
    public Boolean getStartFirst() {
        return this.startFirst;
    }

    /**
     * 排名
     */
    public Integer getRankNum() {
        return this.rankNum;
    }

    /**
     * 比赛结果的额外字段json
     */
    public List<ExtraRaceResultField> getExtraRaceResultFieldList() {
        return this.extraRaceResultFieldList;
    }
}
