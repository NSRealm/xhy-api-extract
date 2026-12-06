package com.shy.common.vo;

import java.util.Date;

/**
 * 任职离任列表展示（对应 xhy_offer_depart，仅含前端所需字段）
 */
public class OfferDepartListVo {
    private Integer id;
    /**
     * 任职人员姓名（个人）
     */
    private String username;
    private String jobName;
    private Date joinTime;
    private Date departTime;
    private String note;
    private String attachment;

    public Integer getId() {
        return this.id;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 任职人员姓名（个人）
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 任职人员姓名（个人）
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    public String getJobName() {
        return this.jobName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public Date getDepartTime() {
        return this.departTime;
    }

    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    public String getNote() {
        return this.note;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public String getAttachment() {
        return this.attachment;
    }

    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }
}
