package com.shy.db.aop;

import com.shy.common.annotation.TaskExecute;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.itfc.TaskCommitSupport;
import com.shy.db.service.TaskService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author lxl
 * @Description 会员任务AOP--提交后修改任务完成状态
 * @createTime 2025年01月08日 11:00:00
 */
@Aspect
@Component
public class MemberTaskAspect {

    @Autowired
    private TaskService taskService;

    @Pointcut("@annotation(com.shy.common.annotation.TaskExecute)")
    public void point() {
    }

    @After("point()")
    public void after(JoinPoint joinPoint){
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        TaskExecute taskExecute = methodSignature.getMethod().getAnnotation(TaskExecute.class);
        if (taskExecute == null) {
            return;
        }
        Object[] args = joinPoint.getArgs();
        TaskCommitSupport taskCommitSupport = (TaskCommitSupport) args[0];
        Long executorId = taskCommitSupport.getExecutorId();
        Long userId = taskCommitSupport.getUserId();
        if(executorId == null && taskExecute.taskType() == SystemMessageTypeEnum.MEMBER_FEE_NOTICE){
            //会费缴纳可以不从任务进去执行
            if(taskCommitSupport.getMemberId() == 0){
                return;
            }
            taskService.batchUpdateExecutorStatus(taskCommitSupport.getShId(), taskCommitSupport.getMemberId(),
                    SystemMessageTypeEnum.MEMBER_FEE_NOTICE.getType(), taskCommitSupport.getUserId());
            return;
        }
        if (executorId == null) {
            return;
        }
        taskService.updateExecutorStatus(executorId, userId);
    }

}
