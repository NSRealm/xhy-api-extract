package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude
public class RemarkDto {

    private Integer id;

    private String remark;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
