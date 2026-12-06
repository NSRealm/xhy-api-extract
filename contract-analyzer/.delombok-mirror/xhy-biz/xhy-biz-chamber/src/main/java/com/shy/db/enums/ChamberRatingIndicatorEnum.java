package com.shy.db.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/30
 */
public enum ChamberRatingIndicatorEnum {

    BASIC(1, "基础条件"), INNER(2, "内部治理"), PERFORMANCE(3, "工作绩效"), ASSESS(4, "社会评价");

    private Integer id;

    private String desc;

    ChamberRatingIndicatorEnum(Integer id, String desc) {
        this.id = id;
        this.desc = desc;
    }

    public Integer getId() {
        return id;
    }
}
