package com.shy.wx.dto;

import javax.validation.constraints.NotNull;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/13
 */
public class ZpSupplyDemandDTO {

    private Long id;

    @NotNull(message = "shId不能为空！")
    private Integer shId;

    /**
     * 用户id
     */
    @NotNull(message = "userId不能为空！")
    private Long userId;

    /**
     * 联系方式
     */
    private String phone;

    /**
     * 供需类型  0需求  1供应
     */
    @NotNull(message = "供需类型不能为空！")
    private Byte type;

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

    private String tags;

    private Boolean callable;

    public Boolean getCallable() {
        return callable;
    }

    public void setCallable(Boolean callable) {
        this.callable = callable;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Byte getType() {
        return type;
    }

    public void setType(Byte type) {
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

    @Override
    public String toString() {
        return "ZpSupplyDemandDTO{" +
                "shId=" + shId +
                ", userId=" + userId +
                ", phone='" + phone + '\'' +
                ", type=" + type +
                ", title='" + title + '\'' +
                ", thumbImg='" + thumbImg + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}
