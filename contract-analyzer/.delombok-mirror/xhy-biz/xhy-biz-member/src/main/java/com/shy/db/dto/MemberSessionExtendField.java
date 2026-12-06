package com.shy.db.dto;

import java.util.Date;

/**
 * @author liujinhua
 * @date 2022/12/16 18:07:02
 */
public class MemberSessionExtendField {
    private Integer xhId;
    private Integer memberType;
    private String label;
    private String type;
    private String width;
    private String placeholder;
    private String optionsValue;
    private Date createTime;
    private Date updateTime;
    private Integer deleted;
    private Integer applySort;
    private Integer applyShow;
    private Integer isNeed;
    private String extendId;

    public Integer getXhId() {
        return this.xhId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getLabel() {
        return this.label;
    }

    public String getType() {
        return this.type;
    }

    public String getWidth() {
        return this.width;
    }

    public String getPlaceholder() {
        return this.placeholder;
    }

    public String getOptionsValue() {
        return this.optionsValue;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Integer getDeleted() {
        return this.deleted;
    }

    public Integer getApplySort() {
        return this.applySort;
    }

    public Integer getApplyShow() {
        return this.applyShow;
    }

    public Integer getIsNeed() {
        return this.isNeed;
    }

    public String getExtendId() {
        return this.extendId;
    }

    public void setXhId(final Integer xhId) {
        this.xhId = xhId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setLabel(final String label) {
        this.label = label;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setWidth(final String width) {
        this.width = width;
    }

    public void setPlaceholder(final String placeholder) {
        this.placeholder = placeholder;
    }

    public void setOptionsValue(final String optionsValue) {
        this.optionsValue = optionsValue;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setApplySort(final Integer applySort) {
        this.applySort = applySort;
    }

    public void setApplyShow(final Integer applyShow) {
        this.applyShow = applyShow;
    }

    public void setIsNeed(final Integer isNeed) {
        this.isNeed = isNeed;
    }

    public void setExtendId(final String extendId) {
        this.extendId = extendId;
    }
}
