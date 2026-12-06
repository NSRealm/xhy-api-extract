package com.shy.db.vo;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/31
 */
public class PrizeResultVo {

    private Integer sortOrder;

    private String prizeLevel;

    private String prizeName;

    private Integer settingNum;

    private Integer actualNum;

    private Integer memberNum;

    private Integer nonMemNum;

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getPrizeLevel() {
        return prizeLevel;
    }

    public void setPrizeLevel(String prizeLevel) {
        this.prizeLevel = prizeLevel;
    }

    public String getPrizeName() {
        return prizeName;
    }

    public void setPrizeName(String prizeName) {
        this.prizeName = prizeName;
    }

    public Integer getSettingNum() {
        return settingNum;
    }

    public void setSettingNum(Integer settingNum) {
        this.settingNum = settingNum;
    }

    public Integer getActualNum() {
        return actualNum;
    }

    public void setActualNum(Integer actualNum) {
        this.actualNum = actualNum;
    }

    public Integer getMemberNum() {
        return memberNum;
    }

    public void setMemberNum(Integer memberNum) {
        this.memberNum = memberNum;
    }

    public Integer getNonMemNum() {
        return nonMemNum;
    }

    public void setNonMemNum(Integer nonMemNum) {
        this.nonMemNum = nonMemNum;
    }
}
