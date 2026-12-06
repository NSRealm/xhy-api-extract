package com.shy.common.event;

import com.shy.common.bo.SignUpSceneUserBo;
import com.shy.common.enums.SignUpSceneOperateEnum;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 报名场景联动事件 —— signup 域报名/取消/删除后发布，供各场景域（activity/examination 等）监听，
 * 处理各自的场景联动（加议程/标签、清座位/删资源、删考试记录等），解除 signup -> 场景域的反向依赖。
 */
public class ExhibitionRegistrationRegistrationEvent extends ApplicationEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 联动涉及的报名用户（报名成功时携带议程/标签选择；取消/删除时仅 signUserId 有意义）
     */
    private final List<Long> signUserId;
    /**
     * 操作人用户 ID（删除场景删考试记录用）
     */
    private final Long userId;
    private final Long memberId;
    private final Long suId;

    public ExhibitionRegistrationRegistrationEvent(Integer shId, List<Long> signUserId, Long userId, Long memberId, Long suId) {
        super(shId);
        this.shId = shId;
        this.signUserId = signUserId;
        this.userId = userId;
        this.memberId = memberId;
        this.suId = suId;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 联动涉及的报名用户（报名成功时携带议程/标签选择；取消/删除时仅 signUserId 有意义）
     */
    public List<Long> getSignUserId() {
        return this.signUserId;
    }

    /**
     * 操作人用户 ID（删除场景删考试记录用）
     */
    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getSuId() {
        return this.suId;
    }
}
