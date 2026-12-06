package com.shy.db.entity;

import javax.persistence.*;
import java.util.Date;

@Table(name = "zp_region_selection")
public class ZpRegionSelection {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "code_value")
    private String codeValue;
    @Column(name = "label")
    private String label;
    @Column(name = "len")
    private Integer len;
    @Column(name = "create_time")
    private Date createTime;
    @Column(name = "update_time")
    private Date updateTime;
    @Column(name = "deleted")
    private Integer deleted;

    public Integer getId() {
        return this.id;
    }

    public String getCodeValue() {
        return this.codeValue;
    }

    public String getLabel() {
        return this.label;
    }

    public Integer getLen() {
        return this.len;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setCodeValue(final String codeValue) {
        this.codeValue = codeValue;
    }

    public void setLabel(final String label) {
        this.label = label;
    }

    public void setLen(final Integer len) {
        this.len = len;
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
}
