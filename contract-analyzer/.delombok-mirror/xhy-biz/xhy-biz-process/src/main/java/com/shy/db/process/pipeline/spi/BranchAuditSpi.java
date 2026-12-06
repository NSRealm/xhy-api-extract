package com.shy.db.process.pipeline.spi;

import com.shy.db.entity.XhyProcess;

/**
 * 分支机构审核 SPI：为 OFFER_AUDIT 和 BRANCH_AUDIT Handler 提供业务数据。
 * <p>
 * 实现端在 xhy-db 的 member spi 包中，通过查询 XhyMemberApply 获取分会信息。
 *
 * @author lxl
 * @since 2026-06-15
 */
public interface BranchAuditSpi {

    /**
     * 获取任职审核的分会 ID（null 表示无任职分会/未选择任职机构）。
     */
    Integer getOfferBranchId(XhyProcess process);

    /**
     * 获取所属分会 ID（0 表示未申请分会）。
     */
    int getBranchId(XhyProcess process);

    /**
     * 当任职分会与所属分会相同时返回 true。
     */
    boolean isSameBranch(XhyProcess process);

    /**
     * 获取从业流程的原执业机构 ID（null/0 表示无原机构）。
     */
    default Long getPractitionerCurrentCompanyId(XhyProcess process) {
        return null;
    }

    /**
     * 获取从业流程的目标执业机构 ID（null/0 表示无目标机构）。
     */
    default Long getPractitionerTargetCompanyId(XhyProcess process) {
        return null;
    }
}
