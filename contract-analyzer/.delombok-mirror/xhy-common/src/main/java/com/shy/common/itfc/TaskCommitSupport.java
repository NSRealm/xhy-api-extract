package com.shy.common.itfc;

/**
 * @author lxl
 * @Description 任务提交载体
 * @createTime 2025年01月08日 14:15:00
 */
public interface TaskCommitSupport {

    Long getExecutorId();

    Long getUserId();

    default Long getMemberId(){
        return 0L;
    }

    Integer getShId();
}
