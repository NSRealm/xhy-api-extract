package com.shy.db.spi.cert;

import java.util.List;

/**
 * 证书申领学时占用 SPI，由 xhy-biz-member 实现，避免 cert 模块依赖 member 域持久化。
 */
public interface CertClassHourBindSpi {

    /**
     * 证书申请提交时占用所选学时；占用条件带学时类型/年度，保证与证书字段一致。
     */
    void bindClassHours(Integer shId, Long userId, Long mcId, List<Long> classHourIds,
                        Integer classHourType, Integer classHourYear);

    /**
     * 审核驳回或删除证书时释放占用学时。
     * 必须带 shId：学时表索引是 (sh_id, member_cert_id)，缺它会退化成全表扫描并锁住整表。
     */
    void releaseClassHours(Integer shId, Long mcId);

    /**
     * 审核通过时确认消耗学时（当前实现为空操作：提交时已占用，通过后保持占用）。
     */
    void confirmClassHours(Long mcId);

    /**
     * 按证书实例查询关联学时明细，必须带 shId：学时表索引以 sh_id 打头，缺它会退化成全表扫描。
     */
    List<CertClassHourRecordBo> getClassHourRecordsByMcId(Integer shId, Long mcId);

    /**
     * 申请前一次性解析所选学时：校验继续教育、年度非空且唯一，并汇总学时。
     * 结果同时用于写证书字段，避免重复查库与重复校验；校验失败抛业务异常，调用方须在占用之前调用。
     */
    CertClassHourApplyBo resolveApplyClassHours(Integer shId, Long userId, List<Long> classHourIds,
                                                Long allowOccupiedMcId);
}
