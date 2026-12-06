package com.shy.db.event;

import com.shy.common.event.UserDeletedEvent;
import com.shy.db.dao.TrainingStudentMapper;
import com.shy.db.entity.XhyTrainingStudent;
import com.shy.db.util.ZPExample;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 用户软删后同步软删学员。
 * 单独放监听，不把整个学员服务注册进超管。同步执行，跟用户删除处在同一个本地事务里。
 */
@Component
public class TrainingStudentUserDeleteListener {

    @Resource
    private TrainingStudentMapper trainingStudentMapper;

    @EventListener
    public void onUserDeleted(UserDeletedEvent event) {
        if (event == null || event.getShId() == null || event.getUserId() == null || event.getUserId() <= 0) {
            return;
        }
        // 没有学员行时更新 0 行。有则只标记删除，不改主键，列表和详情都不再出现这个人。
        ZPExample example = new ZPExample(XhyTrainingStudent.class);
        example.and().andEqualTo("shId", event.getShId())
                .andEqualTo("userId", event.getUserId())
                .andEqualTo("deleted", false);
        XhyTrainingStudent update = new XhyTrainingStudent();
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        trainingStudentMapper.updateByExampleSelective(update, example);
    }
}
