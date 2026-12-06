package com.shy.db.vo;

import com.shy.db.entity.XhyActivityRoundTableUser;

public class ActivityMatchUserVo {
    /**
     * 主键
     */
    private Long id;
    /**
     * 桌号
     */
    private Integer tableNum;
    /**
     * 比赛结果
     */
    private String result;
    /**
     * 红方
     */
    private XhyActivityRoundTableUser redSide;
    /**
     * 黑方
     */
    private XhyActivityRoundTableUser blackSide;

    /**
     * 主键
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 桌号
     */
    public void setTableNum(final Integer tableNum) {
        this.tableNum = tableNum;
    }

    /**
     * 比赛结果
     */
    public void setResult(final String result) {
        this.result = result;
    }

    /**
     * 红方
     */
    public void setRedSide(final XhyActivityRoundTableUser redSide) {
        this.redSide = redSide;
    }

    /**
     * 黑方
     */
    public void setBlackSide(final XhyActivityRoundTableUser blackSide) {
        this.blackSide = blackSide;
    }

    /**
     * 主键
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 桌号
     */
    public Integer getTableNum() {
        return this.tableNum;
    }

    /**
     * 比赛结果
     */
    public String getResult() {
        return this.result;
    }

    /**
     * 红方
     */
    public XhyActivityRoundTableUser getRedSide() {
        return this.redSide;
    }

    /**
     * 黑方
     */
    public XhyActivityRoundTableUser getBlackSide() {
        return this.blackSide;
    }
}
