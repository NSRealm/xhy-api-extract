package com.shy.db.spi.cert;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 证书关联学时记录 BO，供跨域展示。
 */
public class CertClassHourRecordBo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Date eventTime;

    private String content;

    private BigDecimal classHours;

    /**
     * 0可用 1已占用（member_cert_id 非空）
     */
    private Integer usedStatus;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getEventTime() {
        return eventTime;
    }

    public void setEventTime(Date eventTime) {
        this.eventTime = eventTime;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public BigDecimal getClassHours() {
        return classHours;
    }

    public void setClassHours(BigDecimal classHours) {
        this.classHours = classHours;
    }

    public Integer getUsedStatus() {
        return usedStatus;
    }

    public void setUsedStatus(Integer usedStatus) {
        this.usedStatus = usedStatus;
    }
}
