package com.shy.db.enums;

public enum CosInfoEnum {

    ALBUM(0, "相册"),

    ARTICLE(1, "文章封面图"),

    ARTICLE_VIEWS(2, "文章查看"),

    ARTICLE_CONTENT(3, "文章内容"),

    CERTIFICATE(4, "证书"),

    ACTIVITY(5, "活动"),

    ACTIVITY_PRIZE(6, "活动奖品"),

    ACTIVITY_PRIZE_USER(7, "活动中奖人图片"),

    ACTIVITY_REPLY(8, "奖品图片"),

    ACTIVITY_USER(9, "活动用户"),

    ACTIVITY_WXACODE(10, "签到二维码"),

    AD_SPACE(11, "广告位"),

    ALBUM_PHOTO(12, "图片"),

    APPLY_DESCRIBE(13, "申请问卷背景图");

    private final int type;

    private final String name;

    CosInfoEnum(int type, String name) {
        this.type = type;
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public String getName() {
        return name;
    }
}
