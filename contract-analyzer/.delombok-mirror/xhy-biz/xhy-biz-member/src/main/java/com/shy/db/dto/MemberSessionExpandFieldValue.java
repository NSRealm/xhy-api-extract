package com.shy.db.dto;

import java.util.Map;

public class MemberSessionExpandFieldValue {
    /**
     * shId
     */
    private Integer xhId;
    private Long memberId;
    /**
     * 届数
     */
    private Integer sessionNum;
    /**
     * 逻辑删除
     */
    private Integer deleted;
    /**
     * 拓展字段expandId和其对应值的键值对
     */
    private Map<String, String> expandValue;

    /**
     * shId
     */
    public Integer getXhId() {
        return this.xhId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 届数
     */
    public Integer getSessionNum() {
        return this.sessionNum;
    }

    /**
     * 逻辑删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    /**
     * 拓展字段expandId和其对应值的键值对
     */
    public Map<String, String> getExpandValue() {
        return this.expandValue;
    }

    /**
     * shId
     */
    public void setXhId(final Integer xhId) {
        this.xhId = xhId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 届数
     */
    public void setSessionNum(final Integer sessionNum) {
        this.sessionNum = sessionNum;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    /**
     * 拓展字段expandId和其对应值的键值对
     */
    public void setExpandValue(final Map<String, String> expandValue) {
        this.expandValue = expandValue;
    }
}
