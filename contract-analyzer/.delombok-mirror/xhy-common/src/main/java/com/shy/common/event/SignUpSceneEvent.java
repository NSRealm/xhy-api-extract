package com.shy.common.event;

import com.shy.common.bo.SignUpSceneUserBo;
import com.shy.common.enums.SignUpSceneOperateEnum;
import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 报名场景联动事件 —— signup 域报名/取消/删除后发布，供各场景域（activity/examination 等）监听，
 * 处理各自的场景联动（加议程/标签、清座位/删资源、删考试记录等），解除 signup -> 场景域的反向依赖。
 */
public class SignUpSceneEvent extends ApplicationEvent {
    /**
     * 联动时机
     */
    private final SignUpSceneOperateEnum operate;
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 报名主体 ID（活动/培训/考试/展会 id）
     */
    private final Long subjectId;
    /**
     * 报名类型（SignUpTypeEnum 的 type 值）
     */
    private final Integer signType;
    /**
     * 联动涉及的报名用户（报名成功时携带议程/标签选择；取消/删除时仅 signUserId 有意义）
     */
    private final List<SignUpSceneUserBo> users;
    /**
     * 操作人用户 ID（删除场景删考试记录用）
     */
    private final Long userId;

    public SignUpSceneEvent(SignUpSceneOperateEnum operate, Integer shId, Long subjectId, Integer signType, List<SignUpSceneUserBo> users, Long userId) {
        super(users);
        this.operate = operate;
        this.shId = shId;
        this.subjectId = subjectId;
        this.signType = signType;
        this.users = users;
        this.userId = userId;
    }

    /**
     * 联动时机
     */
    public SignUpSceneOperateEnum getOperate() {
        return this.operate;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名主体 ID（活动/培训/考试/展会 id）
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 报名类型（SignUpTypeEnum 的 type 值）
     */
    public Integer getSignType() {
        return this.signType;
    }

    /**
     * 联动涉及的报名用户（报名成功时携带议程/标签选择；取消/删除时仅 signUserId 有意义）
     */
    public List<SignUpSceneUserBo> getUsers() {
        return this.users;
    }

    /**
     * 操作人用户 ID（删除场景删考试记录用）
     */
    public Long getUserId() {
        return this.userId;
    }
}
