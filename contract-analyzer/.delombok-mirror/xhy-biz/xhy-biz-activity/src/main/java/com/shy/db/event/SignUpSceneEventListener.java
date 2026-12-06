package com.shy.db.event;

import com.shy.common.bo.SignUpSceneUserBo;
import com.shy.common.enums.SignUpSceneOperateEnum;
import com.shy.common.event.SignUpSceneEvent;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.ActivityAgendaService;
import com.shy.db.service.ActivityResourceService;
import com.shy.db.service.ActivityTagService;
import com.shy.db.service.MeetingSeatService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报名场景联动事件监听器（activity 域）—— 承接 signup 域发布的 {@link SignUpSceneEvent}，
 * 处理活动域联动（议程/标签/资源/座位）。
 * 考试记录删除联动由 training 域的 TrainingSignUpSceneEventListener 各自监听。
 */
@Component
public class SignUpSceneEventListener {

    @Resource
    private ActivityAgendaService activityAgendaService;
    @Resource
    private ActivityTagService activityTagService;
    @Resource
    private MeetingSeatService meetingSeatService;
    @Resource
    private ActivityResourceService activityResourceService;

    @EventListener(SignUpSceneEvent.class)
    public void handle(SignUpSceneEvent event) {
        switch (event.getOperate()) {
            case SIGNED_UP:
                handleSignedUp(event);
                break;
            case CANCELED:
                handleCanceled(event);
                break;
            case DELETED:
                handleDeleted(event);
                break;
        }
    }

    /** 报名成功：加议程 + 更新标签（内部按 agendaIds/tagIds 是否为空自行跳过） */
    private void handleSignedUp(SignUpSceneEvent event) {
        for (SignUpSceneUserBo bo : event.getUsers()) {
            XhySignUpUser signUpUser = buildSignUpUser(bo);
            activityAgendaService.addAgendaUser(signUpUser);
            activityTagService.updateUserTag(signUpUser);
        }
    }

    /** 取消报名：删资源 + 清座位（活动域） */
    private void handleCanceled(SignUpSceneEvent event) {
        List<Long> signUpUserIds = event.getUsers().stream()
                .map(SignUpSceneUserBo::getSignUserId).collect(Collectors.toList());
        activityResourceService.deleteByActUserIds(event.getShId(), signUpUserIds);
        meetingSeatService.clearSeatByActUserIds(signUpUserIds);
    }

    /** 删除报名：清座位（活动域；考试记录删除由 training 域监听器处理） */
    private void handleDeleted(SignUpSceneEvent event) {
        SignUpSceneUserBo bo = event.getUsers().get(0);
        meetingSeatService.clearSeatByActUserIds(Collections.singletonList(bo.getSignUserId()));
    }

    /** 由 BO 还原报名用户（仅携带联动所需字段） */
    private XhySignUpUser buildSignUpUser(SignUpSceneUserBo bo) {
        XhySignUpUser signUpUser = new XhySignUpUser();
        signUpUser.setId(bo.getSignUserId());
        signUpUser.setSuId(bo.getSuId());
        signUpUser.setShId(bo.getShId());
        signUpUser.setAgendaIds(bo.getAgendaIds());
        signUpUser.setTagIds(bo.getTagIds());
        return signUpUser;
    }

}
