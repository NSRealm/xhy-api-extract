package com.shy.db.vo;

import java.util.Date;

public class MemberLatestUpdateVo {
    /**
     * 会员最新动态创建时间
     */
    private Date createTime;
    /**
     * 动态内容
     */
    private String content;

    /**
     * 会员最新动态创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 动态内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 会员最新动态创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 动态内容
     */
    public String getContent() {
        return this.content;
    }
}
