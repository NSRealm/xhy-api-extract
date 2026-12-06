package com.shy.db.vo;

import java.math.BigDecimal;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/17
 */
public class HonestyScore {

    private Integer recordId;

    private BigDecimal minScore;

    private BigDecimal maxScore;

    private BigDecimal avgScore;

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public BigDecimal getMinScore() {
        return minScore;
    }

    public void setMinScore(BigDecimal minScore) {
        this.minScore = minScore;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }
}
