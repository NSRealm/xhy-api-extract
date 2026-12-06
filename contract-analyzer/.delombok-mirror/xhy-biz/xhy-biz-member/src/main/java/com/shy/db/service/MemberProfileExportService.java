package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ExportTaskBo;
import com.shy.db.bo.MemberProfileExportBo;
import com.shy.db.bo.MemberProfileExportSearchBo;

import javax.servlet.http.HttpServletRequest;

/**
 * 会员信息表导出：会员视图「信息导出」（单份）与会员列表「更多功能 → 信息导出」（按筛选条件）共用一套出件逻辑。
 *
 * <p>两个入口都进导出任务体系，但执行时机不同：单份是即时任务（提交即跑）；
 * 按筛选条件导出是定时调度任务（默认凌晨 02:30 由 {@code MemberProfileBatchExportTask} 领取），
 * 所以它的任务类型是 {@code MEMBER_PROFILE_BATCH_EXPORT}，不注册导出策略。</p>
 */
public interface MemberProfileExportService {

    /**
     * 提交单个会员的导出任务。
     *
     * @param params  入参（memberId 必填）
     * @param request 用于取当前登录账号，写入任务的 userId
     */
    void submitSingle(MemberProfileExportBo params, HttpServletRequest request);

    /**
     * 按会员列表当前筛选条件导出全部命中会员（单次人数上限由实现内校验）。
     *
     * @param params    入参（search 必填）
     * @param principal 当前登录账号：分会/数据范围沿用列表查询那套过滤，保证「看到什么导出什么」
     */
    void submitBySearch(MemberProfileExportSearchBo params, XhyPrincipal principal);

    /**
     * 任务执行入口：按入参分流单份 / 批量，返回最终文件地址。
     *
     * <p>needAttachments 恒为 false（提交时就固定）：zip 由后端自己拼好再上传，出件返回时文件已在 COS 上，
     * 不需要等 COS 打包回调。若把它改回 true，单份导出会停在「文件打包中」等一个永远不会来的回调。</p>
     *
     * @param task 导出任务（含 id、reqParams）
     * @return 单份无附件返回 PDF 地址；其余返回 zip 地址
     */
    String export(ExportTaskBo task);
}
