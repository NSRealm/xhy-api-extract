package com.info.enums;

import com.info.entity.po.XhyCategory;
import org.springframework.beans.BeanUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/10/21
 */
public enum CategoryEnum {

    /**
     * 协会概况
     */
    CHAMBER_GUIDE(11, "协会概况", "", 2, 1, 0, 1),
    /**
     * 协会简介
     */
    CHAMBER_PROFILE(1101, "协会简介", "", 0, 1, 11, 1),
    /**
     * 协会章程
     */
    CHAMBER_ARTICLES(1102, "协会章程", "", 0, 2, 11, 1),
    /**
     * 组织架构
     */
    ORGANIZATIONAL_STRUCTURE(1103, "组织架构", "", 0, 3, 11, 1),
    /**
     * 会务公开
     */
    CONFERENCE_AFFAIRS(1104, "会务公开", "", 0, 4, 11, 1),
    /**
     * 入会须知
     */
    MEMBERSHIP_NOTICE(1105, "入会须知", "", 0, 5, 11, 1),
    /**
     * 协会风采
     */
    MEMBER_GUIDE(12, "协会风采", "", 2, 2, 0, 1),
    /**
     * 协会动态
     */
    NEWS_EVENT(13, "协会动态", "", 2, 3, 0, 1),
    /**
     * 协会要闻
     */
    ASSOCIATION_NEWS(1301, "协会要闻", "", 1, 1, 13, 1),
    /**
     * 公告通知
     */
    ANNOUNCEMENT(1302, "公告通知", "", 1, 2, 13, 1),
    /**
     * 协会活动
     */
    ACTIVITY(14, "协会活动", "", 2, 4, 0, 1),
    /**
     * 协会相册
     */
    ALBUM(15, "协会相册", "", 1, 5, 0, 1),
    /**
     * 申请入会
     */
    CHAMBER_APPLY(16, "申请入会", "", 0, 6, 0, 1),
    /**
     * 协会党建
     */
    PARTY_BUILD(22, "协会党建", "", 2, 7, 0, 1),
    /**
     * 党支部成员
     */
    PARTY_MEMBERS(2201, "党支部成员", "", 1, 1, 22, 1),
    /**
     * 党建新闻
     */
    PARTY_NEWS(2202, "党建新闻", "", 1, 2, 22, 1),
    /**
     * 党支部介绍
     */
    PARTY_INTRODUCTION(2203, "党支部介绍", "", 0, 3, 22, 0),
    /**
     * 党建活动
     */
    PARTY_ACTIVITY(2204, "党建活动", "", 1, 4, 22, 1),
    /**
     * 党史学习
     */
    PARTY_HISTORY(2205, "党史学习", "", 1, 5, 22, 1),
    /**
     * 联系我们
     */
    CONTACT_US(23, "联系我们", "", 0, 8, 0, 1),
    /**
     * 分支机构
     */
    BRANCH(24, "分支机构", "", 2, 9, 0, 0),

    /**
     * 协会风采
     */
    EXPERT_GUIDE(27, "专家风采", "", 2, 10, 0, 1),

    /**
     * 供求信息
     */
    SUPPLY_DEMAND_INFO(28, "供求信息", "", 2, 11, 0, 1),

    /**
     * 在线培训
     */
    ONLINE_TRAINING(29, "在线培训", "", 2, 12, 0, 1);



    private final Integer categorySn;
    private final String categoryName;

    private final String bannerImg;

    private final Integer isList;

    private final Integer orderSort;

    private final Integer parentSn;

    private final Integer online;

    CategoryEnum(Integer categorySn, String categoryName, String bannerImg, Integer isList, Integer orderSort, Integer parentSn, Integer online) {
        this.categorySn = categorySn;
        this.categoryName = categoryName;
        this.bannerImg = bannerImg;
        this.isList = isList;
        this.orderSort = orderSort;
        this.parentSn = parentSn;
        this.online = online;
    }

    public static Set<Integer> notArticleColumn() {
        return new HashSet<>(Arrays.asList(CHAMBER_APPLY.categorySn, CONTACT_US.categorySn, BRANCH.categorySn, ALBUM.categorySn,
                ONLINE_TRAINING.categorySn, EXPERT_GUIDE.categorySn, SUPPLY_DEMAND_INFO.categorySn));
    }

    public static String getCategoryNameBySn(Integer categorySn) {
        for (CategoryEnum value : values()) {
            if (value.categorySn.equals(categorySn)) {
                return value.categoryName;
            }
        }
        return "";
    }

    /**
     * 带文章的栏目categorySn
     */
    public static Set<Integer> defaultColumnSet() {
        return new HashSet<>(Arrays.asList(NEWS_EVENT.categorySn, PARTY_BUILD.categorySn));
    }

    /**
     * 单独模块的categorySn
     */
    public static Set<Integer> moduleCategorySet() {
        return new HashSet<>(Arrays.asList(ACTIVITY.categorySn, MEMBER_GUIDE.categorySn, BRANCH.categorySn));
    }

    /**
     * 需要过滤掉的特殊栏目categorySn
     */
    public static Set<Integer> specialColumnSet() {
        return new HashSet<>(Arrays.asList(2201, 2204));
    }

    /**
     * 需要过滤掉的特殊栏目categorySn
     */
    public static Set<Integer> specialColumnSet2() {
        return new HashSet<>(Arrays.asList(2201, 2204));
    }

    public static List<XhyCategory> toCategoryList(Integer shId) {
        Date now = new Date();
        return Arrays.stream(values()).map(e -> {
            XhyCategory category = new XhyCategory();
            BeanUtils.copyProperties(e, category);
            category.setIsExtend(0);
            category.setShId(shId);
            category.setBannerImg("");
            category.setCategoryImg("");
            category.setCreateTime(now);
            category.setUpdateTime(now);
            return category;
        }).collect(Collectors.toList());
    }

    public static List<XhyCategory> toBranchCategory(Integer shId, Integer branchId) {
        if (branchId == 0) {
            return toCategoryList(shId);
        }
        Date now = new Date();
        return Stream.of(CHAMBER_GUIDE, MEMBER_GUIDE, NEWS_EVENT, ACTIVITY, ALBUM, CHAMBER_PROFILE).map(e -> {
            XhyCategory category = new XhyCategory();
            BeanUtils.copyProperties(e, category);
            category.setIsExtend(0);
            category.setShId(shId);
            category.setBranchId(branchId);
            category.setBannerImg("");
            category.setCategoryImg("");
            category.setCreateTime(now);
            category.setUpdateTime(now);
            return category;
        }).collect(Collectors.toList());
    }

    public static List<Integer> getChamberGuide(Integer branchId) {
        Stream<CategoryEnum> enumStream;
        if (branchId == 0) {
            enumStream = Stream.of(CHAMBER_PROFILE, CHAMBER_ARTICLES, ORGANIZATIONAL_STRUCTURE, CONFERENCE_AFFAIRS, MEMBERSHIP_NOTICE);
        } else {
            enumStream = Stream.of(CHAMBER_PROFILE);
        }
        return enumStream.map(CategoryEnum::getCategorySn).collect(Collectors.toList());
    }

    public Integer getCategorySn() {
        return categorySn;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getBannerImg() {
        return bannerImg;
    }

    public Integer getIsList() {
        return isList;
    }

    public Integer getOrderSort() {
        return orderSort;
    }

    public Integer getParentSn() {
        return parentSn;
    }

    public Integer getOnline() {
        return online;
    }

}
