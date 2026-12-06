package com.shy.common.event;

/**
 * 用户被软删。
 *
 * <p>契约放在公共模块，用户域只负责发布，培训域监听后软删学员，避免用户模块反向依赖培训模块。</p>
 */
public class UserDeletedEvent {
    private final Integer shId;
    private final Long userId;

    public UserDeletedEvent(Integer shId, Long userId) {
        this.shId = shId;
        this.userId = userId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }
}
