package com.shy.db.vo;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/18
 */
public class HonestyIndicatorVo {

    private Integer id;

    private String level1;

    private String level2;

    private Integer level2Id;

    private Integer shId;

    /**
     * 指标
     */
    private String indicator;

    /**
     * 权重
     */
    private Integer weight;

    /**
     * 一票否决
     */
    private Boolean vetoPower;

    /**
     * 附加项
     */
    private Boolean additional;

    /**
     * 是否启用
     */
    private Boolean enabled;

    public Integer getLevel2Id() {
        return level2Id;
    }

    public void setLevel2Id(Integer level2Id) {
        this.level2Id = level2Id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLevel1() {
        return level1;
    }

    public void setLevel1(String level1) {
        this.level1 = level1;
    }

    public String getLevel2() {
        return level2;
    }

    public void setLevel2(String level2) {
        this.level2 = level2;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public String getIndicator() {
        return indicator;
    }

    public void setIndicator(String indicator) {
        this.indicator = indicator;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public Boolean getVetoPower() {
        return vetoPower;
    }

    public void setVetoPower(Boolean vetoPower) {
        this.vetoPower = vetoPower;
    }

    public Boolean getAdditional() {
        return additional;
    }

    public void setAdditional(Boolean additional) {
        this.additional = additional;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
