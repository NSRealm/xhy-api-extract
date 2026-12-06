package com.shy.db.service;

import com.shy.db.dto.MemberDepartApplySubmitDto;
import com.shy.db.entity.XhyMemberDepartApply;
import com.shy.db.vo.MemberDepartApplyVo;

import java.util.List;
import java.util.Map;

public interface MemberDepartApplyService {

    /**
     * 提交退会申请。
     */
    void submit(MemberDepartApplySubmitDto dto, Long applyUserId);

    /**
     * 审批结束时更新退会申请状态，并在通过时正式退会。
     */
    void audit(Integer shId, Integer applyId, Integer auditStatus, String auditRemark);

    /**
     * 详情。
     */
    MemberDepartApplyVo detail(Integer shId, Integer applyId, Long applyUserId, boolean checkOwner);

    /**
     * 当前进行中的退会申请详情。
     */
    MemberDepartApplyVo currentDetail(Integer shId, Long memberId, Long applyUserId, boolean checkOwner);

    /**
     * 按已保存的表单答案导出退会申请 Word。
     */
    String exportWord(Integer shId, Integer applyId, Long applyUserId, boolean checkOwner);

    XhyMemberDepartApply getById(Integer applyId);

    List<XhyMemberDepartApply> getByIds(List<Integer> applyIds);

    Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds);

    List<Long> searchApplySubject(Integer shId, String applySubject);
}
