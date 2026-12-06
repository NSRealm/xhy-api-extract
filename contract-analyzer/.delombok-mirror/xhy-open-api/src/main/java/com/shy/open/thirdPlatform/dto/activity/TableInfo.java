package com.shy.open.thirdPlatform.dto.activity;

import java.util.List;

/**
 * 比赛桌信息
 */
public class TableInfo {
    /**
     * 桌号
     */
    private Integer tableNum;
    /**
     * 参与人员
     */
    private List<ParticipantInfo> participantInfoList;
    /**
     * 该桌的比赛结果
     */
    private String result;

    /**
     * 桌号
     */
    public void setTableNum(final Integer tableNum) {
        this.tableNum = tableNum;
    }

    /**
     * 参与人员
     */
    public void setParticipantInfoList(final List<ParticipantInfo> participantInfoList) {
        this.participantInfoList = participantInfoList;
    }

    /**
     * 该桌的比赛结果
     */
    public void setResult(final String result) {
        this.result = result;
    }

    /**
     * 桌号
     */
    public Integer getTableNum() {
        return this.tableNum;
    }

    /**
     * 参与人员
     */
    public List<ParticipantInfo> getParticipantInfoList() {
        return this.participantInfoList;
    }

    /**
     * 该桌的比赛结果
     */
    public String getResult() {
        return this.result;
    }
}
