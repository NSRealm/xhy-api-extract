package com.shy.db.service;

import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormPageBo;
import com.shy.db.dto.CompanySupplementApplyFieldsDto;
import com.shy.db.dto.MemberSupplementCommitDto;
import com.shy.db.entity.XhyMemberSupplement;

import java.util.List;
import java.util.Map;

public interface MemberSupplementService {

    /**
     * 提交会员信息补录申请
     *
     * @return 补录申请id
     */
    /**
     * @param memberType 会员类型：1 个人，2 单位（与 xhy_member_supplement.member_type 一致）
     */
    Long insert(Integer shId, Integer memberType, Long memberId, Long applyFormId, Long applyUser);

    /**
     * 审核会员信息补录申请
     *
     * @param auditStatus 1 通过，2 拒绝
     */
    void audit(Integer shId, Long id, Integer auditStatus, Long auditUserId, String reason);

    /**
     * 根据id获取补录申请
     */
    XhyMemberSupplement getById(Long id);

    /**
     * 补录申请列表
     */
    PageInfo<XhyMemberSupplement> getList(Integer shId, Integer page, Integer size, Integer auditStatus);

    /**
     * 单位会员信息补录：获取补录表单页面
     */
    CompanySupplementApplyFieldsDto getCompanySupplementApplyPageFields(Integer shId);

    /**
     * 会员信息补录提交
     */
    Long supplementCommit(MemberSupplementCommitDto dto, Long applyUser);

    /**
     * 按页面正在填写的补录答案生成入会申请表。不落库。
     */
    String genCompanySupplementApplyDoc(MemberSupplementCommitDto dto, Long applyUser);

    /**
     * 会员信息补录审核列表
     */
    Map<String, Object> memberSupplementList(Integer shId, Integer page, Integer size, Integer auditStatus);

    /**
     * 会员信息补录审核
     */
    void memberSupplementAudit(Integer shId, Long id, Integer auditStatus, Long auditUserId, String reason);

    /**
     * 会员信息补录详情（暂存表单）
     */
    List<FormPageBo> memberSupplementDetail(Integer shId, Long id);

}
