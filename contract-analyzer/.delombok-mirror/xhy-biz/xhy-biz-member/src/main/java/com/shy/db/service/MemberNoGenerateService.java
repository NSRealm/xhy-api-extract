package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.db.entity.XhyMember;

import java.util.List;

/**
 * 会员编号编排：解析职务/职级/标签/表单后调用编号域 {@link XhyNoService}。
 */
public interface MemberNoGenerateService {

    List<XhyMember> findWithOutMemberNo(Integer shId, List<Long> memberIds);

    void batchGenMemberNo(Integer shId, List<Long> memberIds, String lockKey);

    /**
     * 单会员编号预览/生成（解析职务 tag、职级、表单答案）。
     */
    String genMemberNo(Integer shId, Integer memberType, List<Integer> jobIds, List<FormFieldBo> formAnswers, Long memberId);

    /**
     * 会员创建**提交后**补齐会员编号：无号则原子取号并回写 {@code xhy_member.member_no} 与会员表单答案，
     * 有号直接返回。幂等（按 memberId 短锁）、仅正式会员（isSettle≠1）、失败只记日志不抛异常。
     * <p>
     * 补号范围中「关联申请（linkId&gt;0）不补号」由调用方判断（沿用原审核域口径，避免给已有会员再发号）。
     * <p>
     * 放在提交后执行：取号不再占用建会员事务的锁窗口；证书生成依赖本方法回填的 memberNo，故必须在发证之前调用。
     *
     * @return 最终编号；未配置编号规则或补号失败时返回 null（不阻断会员创建）
     */
    String fillMemberNoAfterCreate(Integer shId, Long memberId, MemberFormDto memberFormDto);
}
