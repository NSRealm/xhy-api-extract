package com.shy.db.service;

import com.shy.db.entity.TKJob;

import java.util.List;

/**
 * 任职申请只读查询（member 域）：任职数量上限校验、可申请职务列表。
 *
 * <p>从 {@link MemberOfferService} 拆出的只读面：{@code MemberOfferApplySpiImpl} 只为这两项读能力，
 * 本不需要注入承担写路径（新增/更新/删除任职）的 MemberOfferService，而 MemberOfferServiceImpl
 * 反向依赖该 SPI，两边互注即成环 —— 原先靠 SPI 实现侧字段上的 @Lazy 遮蔽
 * （xhy Bean 循环依赖治理 #4049 环1）。写路径与事务仍留在 MemberOfferServiceImpl。</p>
 */
public interface MemberOfferApplyQueryService {

    /**
     * 任职申请数量上限校验：超过协会配置的上限时抛业务异常（只读，不写库）
     */
    void countOfferLimit(Integer shId, Long memberId);

    /**
     * 任职申请缴费限制校验：协会配置了「申请缴费限制」时，申请人本人会籍必须存在，
     * 且已缴费至（payed_to）不早于配置日期；未配置时直接放行。
     */
    void checkOfferApplyPayedTo(Integer shId, Long memberId);

    /**
     * 可申请的职务列表（jobId 为空时取该会员当前职务）
     */
    List<TKJob> getApplyJobList(Integer shId, Long memberId, Integer jobId, Integer branchId);
}
