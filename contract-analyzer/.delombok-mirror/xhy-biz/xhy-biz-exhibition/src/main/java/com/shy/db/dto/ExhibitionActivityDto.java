package com.shy.db.dto;

import java.util.List;

/**
 * @author zhaoli
 * @date 2023/7/18
 * @desc
 */
public class ExhibitionActivityDto {

    private String title;

    private String thumbImg;

    private List<Integer> activityIds;

    public String getThumbImg() {
        return thumbImg;
    }

    public void setThumbImg(String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Integer> getActivityIds() {
        return activityIds;
    }

    public void setActivityIds(List<Integer> activityIds) {
        this.activityIds = activityIds;
    }
}
