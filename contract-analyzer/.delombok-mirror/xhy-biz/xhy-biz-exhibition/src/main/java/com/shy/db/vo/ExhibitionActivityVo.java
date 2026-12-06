package com.shy.db.vo;

import com.shy.db.entity.XhyActivity;

import java.util.List;

/**
 * @author zhaoli
 * @date 2023/7/18
 * @desc
 */
public class ExhibitionActivityVo {

    private String title;

    private String thumbImg;

    private List<XhyActivity> activitys;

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

    public List<XhyActivity> getActivitys() {
        return activitys;
    }

    public void setActivitys(List<XhyActivity> activitys) {
        this.activitys = activitys;
    }
}
