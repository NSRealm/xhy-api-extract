package com.shy.db.vo;

import java.math.BigDecimal;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/18
 */
public class HonestyIndicatorScoreVo {

    private Long indScoreId;

    private Integer indicatorId;

    private BigDecimal score;

    private BigDecimal weight;

    private String remark;

    private Boolean vetoPower;

    public Boolean getVetoPower() {
        return vetoPower;
    }

    public void setVetoPower(Boolean vetoPower) {
        this.vetoPower = vetoPower;
    }

    public String getRemark() {
        return remark;
    }

    public Long getIndScoreId() {
        return indScoreId;
    }

    public void setIndScoreId(Long indScoreId) {
        this.indScoreId = indScoreId;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public BigDecimal getWeight() {
        return weight == null ? BigDecimal.ZERO : weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public Integer getIndicatorId() {
        return indicatorId;
    }

    public void setIndicatorId(Integer indicatorId) {
        this.indicatorId = indicatorId;
    }

    public BigDecimal getScore() {
        return score == null ? BigDecimal.ZERO : score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }
}
