package com.shy.db.dto;

import com.shy.db.vo.HonestyIndicatorScoreVo;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/18
 */
public class HonestyUserScoreDto {

    private Long userId;

    private Integer shId;

    private Integer recordId;

    private String remark;

    private String vetoIndicator;

    private List<HonestyIndicatorScoreVo> indicatorIds;

    public String getVetoIndicator() {
        return vetoIndicator;
    }

    public void setVetoIndicator(String vetoIndicator) {
        this.vetoIndicator = vetoIndicator;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public List<HonestyIndicatorScoreVo> getIndicatorIds() {
        return indicatorIds;
    }

    public void setIndicatorIds(List<HonestyIndicatorScoreVo> indicatorIds) {
        this.indicatorIds = indicatorIds;
    }
}
