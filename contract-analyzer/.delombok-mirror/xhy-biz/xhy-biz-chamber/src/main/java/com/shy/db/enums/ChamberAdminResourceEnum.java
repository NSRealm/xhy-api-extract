package com.shy.db.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/28
 */
public enum ChamberAdminResourceEnum {

    INFORMATION_RELEASE(1, "/new", "信息发布"),
    CHAMBER_COLUMN(2, "/column", "协会版块"),
    ACTIVITY_MANAGE(3, "/activitySet", "活动管理"),
    MEMBER_MANAGE(4, "/user", "会员管理"),
    NO_MEMBER_MANAGE(5, "/guest", "非会员管理"),
    MERCHANT_MANAGE(6, "/business", "商家管理"),
    FINANCIAL_MANAGE(7, "/finance", "财务管理"),
    WEB_SITE(8, "/pc", "协会官网"),
    SMS_MANAGE(9, "/sms", "短信通知"),
    SETTING_MANAGE(10, "/set", "设置管理");

    private final Integer id;

    private final String path;

    private final String desc;

    ChamberAdminResourceEnum(Integer id, String path, String desc) {
        this.id = id;
        this.path = path;
        this.desc = desc;
    }

    public Integer getId() {
        return id;
    }

    public String getPath() {
        return path;
    }

    public String getDesc() {
        return desc;
    }

    public static String getPathById(Integer id) {
        for (ChamberAdminResourceEnum value : ChamberAdminResourceEnum.values()) {
            if (value.getId().equals(id)) {
                return value.path;
            }
        }
        return "";
    }

    public static List<String> getAllPath() {
        return Arrays.stream(ChamberAdminResourceEnum.values())
                .map(ChamberAdminResourceEnum::getPath)
                .collect(Collectors.toList());
    }
}
