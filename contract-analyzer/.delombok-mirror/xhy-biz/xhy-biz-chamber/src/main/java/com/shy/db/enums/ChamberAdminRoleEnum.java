package com.shy.db.enums;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/28
 */
public enum ChamberAdminRoleEnum {

    ALL_MANAGE(1, "总管", ""),
    PROPAGANDA_MANAGE(2, "宣传主管", "1,2,8"),
    MEMBER_MANAGE(3, "会员主管", "4,5"),
    ACTIVITY_MANAGE(4, "活动主管", "3"),
    COMMERCIAL_MANAGE(5, "商务主管", "6"),
    FINANCIAL_MANAGE(6, "财务主管", "7"),
    MAINTAIN_MANAGE(7, "系统维护", "10");

    private final Integer id;

    private final String desc;

    private final String resources;

    ChamberAdminRoleEnum(Integer id, String desc, String resources) {
        this.id = id;
        this.desc = desc;
        this.resources = resources;
    }

    public Integer getId() {
        return id;
    }

    public String getDesc() {
        return desc;
    }

    public static List<Integer> getResources(Integer id) {
        for (ChamberAdminRoleEnum value : values()) {
            if (value.getId().equals(id))
                return Arrays.stream(value.resources.split(",")).map(Integer::parseInt).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
