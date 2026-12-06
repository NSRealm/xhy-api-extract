package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.vo.FieldStatVo;
import com.shy.common.vo.MemberListItem;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.spi.form.BizFieldAnswerSpi;

import java.util.List;
import java.util.Map;

/**
 * 会籍表单读写（member 域内，依赖 xhy-db-form）。
 */
public interface MemberFormService extends BizFieldAnswerSpi {

    Map<Long, Map<Long, List<List<FormFieldBo>>>> memberAllFields(Integer shId, Long memberId, boolean onlyShow);

    void updateWithFields(Integer shId, MemberFormDto memberForm);

    void saveFromAnswer(Integer shId, MemberFormDto memberFormDto);

    void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit);

    /**
     * 管理端编辑业务字段答案：先按 shId 校验字段归属，再写答案。
     */
    void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit, Integer shId);

    /**
     * 为会员列表项填充列表展示用表单答案（含联系人合并、手机号脱敏）。
     *
     * <p>入参用 `List&lt;? extends MemberListItem&gt;`：专委会关注列表的行对象是 MemberListItem 的子类，
     * 需要直接补答案而不额外复制一份行数据（复制会丢 PageHelper 的分页总数）。</p>
     *
     * @param needCoverMobile 为 null 表示按协会配置强制脱敏
     */
    void fillMemberListFieldAnswers(Integer shId, List<? extends MemberListItem> list, Integer memberType, Boolean needCoverMobile);

    List<FormPageBo> delegateFields(Integer shId, Long memberId);

    List<FormPageBo> contactFields(Integer shId, Long memberId);

    List<FormFieldBo> getStatFields(Integer shId, Integer memberType);

    List<FieldStatVo> fieldStat(Integer shId, Integer memberType, Long fieldId, Integer branchId);

    List<FormPageBo> getMemberPagesWithAnswer(Integer shId, Long memberId, Integer memberType);

    /**
     * 填充会员详情中的业务表单页（代表人/单位/联系人等）。
     */
    void attachMemberBizFormPages(Integer shId, Long memberId, XhyMember member, XhyUser user, MemberFormInfo memberFormInfo);
}
