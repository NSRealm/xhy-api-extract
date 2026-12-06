package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author lxl
 * @Description 相册删除事件
 * @createTime 2026年07月22日
 */
public class AlbumDeleteEvent extends ApplicationEvent {

    private Integer shId;

    private Integer albumId;

    public AlbumDeleteEvent(Integer shId, Integer albumId) {
        super(albumId);
        this.shId = shId;
        this.albumId = albumId;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Integer getAlbumId() {
        return albumId;
    }

    public void setAlbumId(Integer albumId) {
        this.albumId = albumId;
    }
}
