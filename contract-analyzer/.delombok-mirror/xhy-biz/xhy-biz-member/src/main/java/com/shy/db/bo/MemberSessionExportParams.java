package com.shy.db.bo;

import java.util.List;

/**
 * @author liujinhua
 * @date 2022/12/15 18:01:28
 */
public class MemberSessionExportParams {
    private Integer shId;
    private Integer sessionNum;
    private Long memberId;
    private List<String> fields;

    public Integer getShId() {
        return this.shId;
    }

    public Integer getSessionNum() {
        return this.sessionNum;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public List<String> getFields() {
        return this.fields;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSessionNum(final Integer sessionNum) {
        this.sessionNum = sessionNum;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setFields(final List<String> fields) {
        this.fields = fields;
    }
}
