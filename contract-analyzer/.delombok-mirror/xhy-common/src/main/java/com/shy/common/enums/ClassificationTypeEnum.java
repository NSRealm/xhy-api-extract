package com.shy.common.enums;

/**
 * @author lxl
 * @Description 分类类型枚举类
 * @createTime 2023年08月01日 09:05:00
 */
public enum ClassificationTypeEnum {

    /**
     * 专家
     */
    EXPERT(1),
    /**
     * 分支机构
     */
    BRANCH(2),
    /**
     * 相册
     */
    ALBUM(3),
    /**
     * 会刊
     */
    PERIODICAL(4),
    /**
     * 文件库
     */
    SPECIAL_FILE(5),
    /**
     * 在线培训
     */
    TRAINING(6),
    /**
     * 行业标签
     */
    INDUSTRY(8),
    /**
     * 文章标签
     */
    ARTICLE(9),
    /**
     * 联系人类型
     */
    CONTACT_TYPE(10),
    /**
     * 会员编号分类
     */
    MEMBER_NO_TYPE(11),
    /**
     * 评价指标分类
     */
    EVALUATION_TYPE(12),
    /**
     * 证书分类
     */
    CERT(13),
    /**
     * 项目类型
     */
    PROJECT_TYPE(14),
    /**
     * 活动
     */
    ACTIVITY(16),
    /**
     * 项目地图
     */
    COMPANY_SHOW(17),
    /**
     * 考试分类
     */
    EXAMINATION(18),
    /**
     * 供需分类（迁自 zp_supply_tag.type=0）
     */
    SUPPLY_DEMAND(19),
    /**
     * 项目合作分类（迁自 zp_supply_tag.type=1，工商联项目）
     */
    SUPPLY_PROJECT(20),
    /**
     * 协会标签（迁自 zp_supply_tag.type=2，入驻商会标签）
     */
    CHAMBER_TAG(21),
    /**
     * 产品分类（迁自 zp_supply_tag.type=3）
     */
    SUPPLY_PRODUCT(22);

    private final Integer type;

    ClassificationTypeEnum(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }
}
