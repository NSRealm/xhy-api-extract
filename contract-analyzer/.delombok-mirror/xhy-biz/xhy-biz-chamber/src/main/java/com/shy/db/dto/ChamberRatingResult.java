package com.shy.db.dto;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/30
 */
public class ChamberRatingResult {

    private Integer recordId;

    private Integer shId;

    private BigDecimal basicScore;

    /**
     * 内部治理得分
     */
    private BigDecimal innerScore;

    /**
     * 工作绩效得分
     */
    private BigDecimal performanceScore;

    /**
     * 社会评价得分
     */
    private BigDecimal assessScore;

    private Map<Integer, BigDecimal> scores;

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public BigDecimal getBasicScore() {
        return basicScore == null ? BigDecimal.ZERO : basicScore;
    }

    public void setBasicScore(BigDecimal basicScore) {
        this.basicScore = basicScore;
    }

    public BigDecimal getInnerScore() {
        return innerScore == null ? BigDecimal.ZERO : innerScore;
    }

    public void setInnerScore(BigDecimal innerScore) {
        this.innerScore = innerScore;
    }

    public BigDecimal getPerformanceScore() {
        return performanceScore == null ? BigDecimal.ZERO : performanceScore;
    }

    public void setPerformanceScore(BigDecimal performanceScore) {
        this.performanceScore = performanceScore;
    }

    public BigDecimal getAssessScore() {
        return assessScore == null ? BigDecimal.ZERO : assessScore;
    }

    public void setAssessScore(BigDecimal assessScore) {
        this.assessScore = assessScore;
    }

    public Map<Integer, BigDecimal> getScores() {
        return scores;
    }

    public void setScores(Map<Integer, BigDecimal> scores) {
        this.scores = scores;
    }
}
