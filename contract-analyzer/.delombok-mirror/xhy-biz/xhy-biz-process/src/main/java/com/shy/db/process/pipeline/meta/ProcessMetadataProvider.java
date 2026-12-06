package com.shy.db.process.pipeline.meta;

import com.shy.common.dto.ProcessDetail;
import com.shy.db.entity.XhyProcess;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 流程元数据提供者：为待办列表 / 详情页提供业务摘要信息。
 * <p>
 * 替代旧 {@code AbstractProcessHandler} 的 4 个抽象方法：
 * {@code getApplySubject() / fillApplyDigest() / searchApplySubject() / getMsgTitle()}
 * <p>
 * 每个 ProcessType 一个实现，通常 20-30 行。
 * 实现端通过 {@code @Component} 注册，Engine 按 processType 查找。
 *
 * @author lxl
 * @since 2026-06-15
 */
public interface ProcessMetadataProvider {

    /** 本 Provider 适用的 ProcessType 值 */
    int processType();

    /** 批量获取申请主题（用于待办列表） */
    default Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return Collections.emptyMap();
    }

    /** 填充申请摘要（待办详情 / 标题 / 表单答案 / 扩展字段） */
    default void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
    }

    /** 按关键词搜索申请事项，返回匹配的 processId 列表 */
    default List<Long> searchApplySubject(Integer shId, String applySubject) {
        return Collections.emptyList();
    }

    /** 获取审批结果消息标题：1=通过，其他=驳回 */
    default String getMsgTitle(int auditStatus) {
        return auditStatus == 1 ? "申请已通过" : "申请未通过";
    }
}
