package com.shy.db.service;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.db.bo.MemberSearchBo;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员信息导出（列表/全量/单会员文档/会费预警）。
 */
public interface MemberExportService {

    String exportMemberInfo(Integer shId, Long memberId);

    /**
     * 导出会员入会申请表 Word，可将会员等级覆盖为指定职务（用于等级变更申请表下载）
     *
     * @param overrideJobId 覆盖用的会员等级 id，为空则使用会员当前等级
     */
    String exportMemberInfo(Integer shId, Long memberId, Integer overrideJobId);

    /**
     * 导出入会申请表。可覆盖等级，并按页面 flag 用本次填写的答案覆盖对应页（联络人可多条）。
     *
     * @param flagAnswers key=页面 flag，value=该页每一条的字段答案；为空则不覆盖
     */
    String exportMemberApplyDoc(Integer shId, Long memberId, Integer overrideJobId,
                                Map<Integer, List<List<FormFieldBo>>> flagAnswers);

    String exportOfferInfo(Integer shId, Long offerId);

    String exportMemberInfo(MemberSearchBo params, String exportType, ExportTaskBo task);

    void exportAllMemberInfo(Integer shId, Date startTime, Date endTime, Long taskId, String saveKey, Long adminId);

    String exportMemberFeeExpireRecord(Integer shId, Date expireTime, Long adminId, String keyword,
                                       Boolean expired, HttpServletRequest request, List<Long> memberIds, Integer jobId);
}
