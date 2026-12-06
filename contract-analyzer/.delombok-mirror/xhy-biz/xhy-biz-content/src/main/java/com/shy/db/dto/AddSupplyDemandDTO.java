package com.shy.db.dto;

import javax.validation.constraints.NotNull;
import java.util.Date;

public class AddSupplyDemandDTO {

    /**
     * 供需记录id
     */
    private Long id;
    /**
     * 商会id
     */
    @NotNull(message = "shId不能为空！")
    private Integer shId;

    /**
     * 用户id
     */
    @NotNull(message = "用户id不能为空！")
    private Long userId;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 联系方式
     */
    @NotNull(message = "联系方式不能为空！")
    private String phone;

    /**
     * 显示的发布人
     */
    private String displayedPublisher;

    /**
     * 供需类型  0需求  1供应
     */
    @NotNull(message = "供需类型不能为空！")
    private Integer type;

    /**
     * 供需标题
     */
    @NotNull(message = "供需标题不能为空！")
    private String title;

    /**
     * 供需配图
     */
    @NotNull(message = "供需配图不能为空！")
    private String thumbImg;

    /**
     * 供需内容
     */
    @NotNull(message = "供需内容不能为空！")
    private String content;

    /**
     * 供需标签
     */
    private String tags;

    /**
     * 单位(公司)名称
     */
    private String companyName;

    /**
     * 供需分类分类所有id
     */
    private String supplyTagIds;

    /**
     * 供需分类分类所有id
     */
    private String supplyTagNames;

    /**
     * 过期时间
     */
    private Date expireTime;

    public Date getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDisplayedPublisher() {
        return displayedPublisher;
    }

    public void setDisplayedPublisher(String displayedPublisher) {
        this.displayedPublisher = displayedPublisher;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getThumbImg() {
        return thumbImg;
    }

    public void setThumbImg(String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getSupplyTagIds() {
        return supplyTagIds;
    }

    public void setSupplyTagIds(String supplyTagId) {
        this.supplyTagIds = supplyTagId;
    }

    public String getSupplyTagNames() {
        return supplyTagNames;
    }

    public void setSupplyTagNames(String supplyTagNames) {
        this.supplyTagNames = supplyTagNames;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
