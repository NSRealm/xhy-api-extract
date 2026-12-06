package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.db.entity.XhyMemberOffer;

import java.util.List;

/**
 * 任职编号编排服务。
 * <p>
 * 与会员编号一致的约定：
 * 1. 未配置「任职编号」规则时**不生成、不报错**，编号留空；
 * 2. 已有编号只判重、不重算；
 * 3. 取号走编号域的数据库原子分配（{@code XhyNoRuleAllocator}），撞号则跳号重试（上限 Nacos {@code offer.no.collisionRetryMax}）；
 * 4. 生成结果双写：{@code xhy_member_offer.member_no} 列 + 字段池答案（与会员编号共用字段池字段 {@code memberNo}，靠 recordId 区分）。
 */
public interface OfferNoGenerateService {

    /**
     * 生成任职编号（已有编号则只判重，不重算）。
     * <p>
     * 生成结果会**回写到 {@code offer.memberNo}**，调用方随后的 insert / batchInsert 即带上该列；
     * 未配置规则时不生成（返回 null、字段保持空）。
     *
     * @param shId           协会 id
     * @param offer          任职记录（机构/职务以实体为准；生成结果回写其 memberNo）
     * @param providedAnswers 提交上来的任职表单答案，可为空（为空时取库里的任职表单答案）
     * @return 最终编号；未配置规则时返回 null（不生成）
     */
    String generateNo(Integer shId, XhyMemberOffer offer, List<FormFieldBo> providedAnswers);

    /**
     * 批量补号：只给编号为空的任职补号（已有编号不动）。
     *
     * @param offerIds 限定任职 id，可为空表示全协会
     * @return 实际生成条数
     */
    int batchGenOfferNo(Integer shId, List<Long> offerIds);

    /**
     * 取号（不落库、不写答案），供详情页「生成」按钮预览。
     *
     * @param excludeOfferId 排除自身，可为空
     * @return 编号；未配置规则时返回 null
     */
    String getCurrentOfferNo(Integer shId, Integer branchId, Integer jobId, Long excludeOfferId);

    /**
     * 校验任职编号是否可用（同协会内不重复）。
     */
    void judgeOfferNo(Integer shId, String memberNo, Long excludeOfferId);

    /**
     * 保存手工填写/修改的任职编号：判重 + 落列 + 写字段池答案。
     *
     * @param memberNo 为空时不做修改（避免误清空历史编号）
     */
    void updateOfferNo(Integer shId, Long offerId, String memberNo);

    /**
     * 把任职编号写进任职字段池答案（recordId = offerId）。
     * <p>
     * 与会员编号共用字段池字段 {@code memberNo}，但 recordId 分别是 memberId / offerId，互不影响。
     */
    void saveNoAnswer(Integer shId, Long offerId, String memberNo);
}
