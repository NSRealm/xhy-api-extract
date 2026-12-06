package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author lxl
 * @Description 标签删除事件
 * @createTime 2023年08月01日 09:57:00
 */
public class TagDeleteEvent extends ApplicationEvent {

    private Integer shId;

    private Integer tagId;

    private Integer type;

    public TagDeleteEvent(Integer shId, Integer tagId,Integer type) {
        super(tagId);
        this.shId = shId;
        this.type = type;
        this.tagId = tagId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Integer getTagId() {
        return tagId;
    }

    public void setTagId(Integer tagId) {
        this.tagId = tagId;
    }
}
