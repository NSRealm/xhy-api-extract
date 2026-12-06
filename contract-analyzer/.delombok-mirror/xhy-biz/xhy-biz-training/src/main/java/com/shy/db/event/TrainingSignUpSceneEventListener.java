package com.shy.db.event;

import com.shy.common.bo.SignUpSceneUserBo;
import com.shy.common.enums.SignUpSceneOperateEnum;
import com.shy.common.event.SignUpSceneEvent;
import com.shy.db.dao.ZpExaminationResultMapper;
import com.shy.db.entity.ZpExaminationResult;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.util.ZPExample;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * 报名场景联动事件监听器（training 域）—— 考试报名记录删除联动。
 * 原装配层 SignUpSceneEventListener 的考试分支随 activity 域拆分拆出，各域各自监听：
 * 活动域监听器处理议程/标签/资源/座位，本监听器只处理考试记录删除。
 */
@Component
public class TrainingSignUpSceneEventListener {

    @Resource
    private ZpExaminationResultMapper examinationResultMapper;

    @EventListener(SignUpSceneEvent.class)
    public void handle(SignUpSceneEvent event) {
        // 仅删除报名场景且为考试报名时处理考试记录联动
        if (event.getOperate() != SignUpSceneOperateEnum.DELETED || event.getUsers().isEmpty()) {
            return;
        }
        if (!Objects.equals(event.getSignType(), SignUpTypeEnum.EXAM.getType())) {
            return;
        }
        SignUpSceneUserBo bo = event.getUsers().get(0);
        deleteExamResult(event, bo);
    }

    /** 同步删除报名人员关联的考试记录（考试场景） */
    private void deleteExamResult(SignUpSceneEvent event, SignUpSceneUserBo bo) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.or().andEqualTo("signUserId", bo.getSignUserId()).andEqualTo("deleted", false);
        example.or().andEqualTo("examinationId", event.getSubjectId())
                .andEqualTo("userId", bo.getUserId())
                .andIsNull("signUserId")
                .andEqualTo("deleted", false);
        ZpExaminationResult examResult = new ZpExaminationResult();
        examResult.setDeleted(true);
        examResult.setUpdateTime(new Date());
        examinationResultMapper.updateByExampleSelective(examResult, example);
    }
}
