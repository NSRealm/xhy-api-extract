package com.shy.db.enums;

/**
 * 小程序底部导航栏类型 此处仅记录初始化的类型 前端可能会有更多的自定义类型
 * @author ：ZhaoYuhao
 * @date   ：2025/7/24 14:58
 */
public enum MinaBottomTypeEnum {
    HOME("home", "首页", "pages/home/home"), NEWS("news", "动态", "pages/news/news"), ACTIVITY("activity", "活动", "pages/activity/activity"), MINE("mine", "我的", "pages/mine/mine");
    /**
     * 类型
     */
    private final String type;
    /**
     * 标题
     */
    private final String title;
    /**
     * 路径
     */
    private final String path;

    public static MinaBottomTypeEnum getByType(String type) {
        for (MinaBottomTypeEnum typeEnum : MinaBottomTypeEnum.values()) {
            if (typeEnum.getType().equals(type)) {
                return typeEnum;
            }
        }
        return null;
    }

    /**
     * 类型
     */
    public String getType() {
        return this.type;
    }

    /**
     * 标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 路径
     */
    public String getPath() {
        return this.path;
    }

    private MinaBottomTypeEnum(final String type, final String title, final String path) {
        this.type = type;
        this.title = title;
        this.path = path;
    }
}
