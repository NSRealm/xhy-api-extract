package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 评论弹幕事件
 *
 * @author lxl
 * @since 2026-07-22
 */
public class CommentAdviseEvent extends ApplicationEvent {

    /**
     * 操作类型
     */
    public enum Operate {
        /** 评论转弹幕 */
        REPLY,
        /** 删除弹幕 */
        DELETE,
        /** 批量初始化弹幕 */
        INIT
    }

    private Integer shId;
    private Integer activityId;
    private Long commentId;
    private Long userId;
    private Operate operate;

    /**
     * REPLY / DELETE 事件
     */
    public CommentAdviseEvent(Integer shId, Integer activityId, Long commentId, Long userId, Operate operate) {
        super(commentId);
        this.shId = shId;
        this.activityId = activityId;
        this.commentId = commentId;
        this.userId = userId;
        this.operate = operate;
    }

    /**
     * INIT 事件
     */
    public CommentAdviseEvent(Integer shId, Integer activityId, Operate operate) {
        super(activityId);
        this.shId = shId;
        this.activityId = activityId;
        this.operate = operate;
    }

    public Integer getShId() {
        return shId;
    }

    public Integer getActivityId() {
        return activityId;
    }

    public Long getCommentId() {
        return commentId;
    }

    public Long getUserId() {
        return userId;
    }

    public Operate getOperate() {
        return operate;
    }
}
