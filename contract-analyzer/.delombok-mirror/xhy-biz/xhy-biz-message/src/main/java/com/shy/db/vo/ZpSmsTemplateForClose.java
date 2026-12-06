package com.shy.db.vo;

import java.io.Serializable;


public class ZpSmsTemplateForClose implements Serializable {

    private Integer id;

    private String type;

    private Integer isClosed;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(Integer isClosed) {
        this.isClosed = isClosed;
    }


}