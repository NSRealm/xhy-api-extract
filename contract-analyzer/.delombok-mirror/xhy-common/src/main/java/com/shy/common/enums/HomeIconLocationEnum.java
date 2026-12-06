package com.shy.common.enums;

/**
 * 工具栏位置枚举，对应 xhy_home_icon.location 的固定取值。
 *
 * 注意：location 除下列固定值外，还会被写成「收纳盒行的主键」（收纳盒自身也是一行 xhy_home_icon，
 * type_name='utilBox'，其盒内工具的 location 就是这一行的 id）。新增固定位置值时务必确认不会与
 * 自增主键的小号撞值——低位 id 已被协会初始化时批量写入的首页/我的图标占掉，收纳盒是后建行。
 */
public enum HomeIconLocationEnum {

    /**
     * 活动工具栏：活动详情页上自定义入口的那一排，主体 id 是活动 id
     */
    ACTIVITY_TOOLBAR(3),

    /**
     * 活动模板工具栏：配在活动模板上（主体 id 是模板 id），
     * 用模板创建活动时整批复制成 {@link #ACTIVITY_TOOLBAR} 的行。
     */
    ACTIVITY_TEMPLATE_TOOLBAR(8);

    private final Integer type;

    HomeIconLocationEnum(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }
}
