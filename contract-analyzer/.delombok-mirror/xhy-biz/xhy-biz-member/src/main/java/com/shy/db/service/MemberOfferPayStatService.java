package com.shy.db.service;

import com.shy.common.dto.export.OfferPayStatExportDto;
import com.shy.db.vo.OfferPayStatPageVo;
import com.shy.db.vo.OfferPayStatPaymentVo;

import java.util.List;

/**
 * 任职缴费统计（task4160）：按当前届年份列展示在任任职的会籍缴费。
 *
 * <p>年度归属口径：一笔缴费的会费年度从 {@code start_time} 所在年开始，覆盖 {@code N} 个年度
 * （{@code N = YEAR(end_time) - YEAR(start_time) + 1}，区间不可用时退回 {@code pay_years}），
 * 每年记 {@code payment / N}；终身缴费只在起始年记全额。详见设计说明书 §1「数值口径」。</p>
 *
 * @author chengzhihui
 * @date 2026/11/26
 */
public interface MemberOfferPayStatService {

    /**
     * 统计分页：机构 + 当前届 → 年份列 + 每行各年金额与合计。
     *
     * @param shId     协会 id
     * @param branchId 机构 id（0 = 总会）
     * @param keyword  姓名/手机号/单位名称，可空
     * @param page     页码
     * @param size     每页条数
     */
    OfferPayStatPageVo page(Integer shId, Integer branchId, String keyword, Integer page, Integer size);

    /**
     * 某条任职在本届时间范围内的会籍缴费明细（需求附图 2）。
     *
     * @param shId    协会 id
     * @param offerId 任职 id
     */
    List<OfferPayStatPaymentVo> paymentList(Integer shId, Long offerId);

    /**
     * 解析导出任务标题（缺省值）：任职缴费统计_{机构名}_第N届。
     *
     * <p>导出走异步线程，取不到登录态，机构范围与必填校验必须在**提交线程**做，
     * 所以提交接口在 addTask 之前先调本方法：既拿标题，也完成一次机构校验。</p>
     *
     * @param shId     协会 id
     * @param branchId 机构 id（0 = 总会）
     */
    String resolveExportTitle(Integer shId, Integer branchId);

    /**
     * 导出执行（异步导出任务调用）：与页面同口径，导出不翻页。
     *
     * @param dto 提交时落库的筛选条件
     * @return COS 下载地址
     */
    String export(OfferPayStatExportDto dto);
}
