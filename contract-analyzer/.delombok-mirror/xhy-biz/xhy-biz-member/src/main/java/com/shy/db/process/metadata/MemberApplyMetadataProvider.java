package com.shy.db.process.metadata;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.dto.SimpleFormAnswer;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.UserApplyService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 入会申请元数据。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class MemberApplyMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private UserApplyService userApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.MEMBER_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return userApplyService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        Map<String, Object> map = userApplyService.getAnswerListByApplyId(process.getSubjectId(), true);
        ProcessApplyDigest d = detail.getApplyDigest();
        Object ans = map.get("ansMap");
        if (ans instanceof List) {
            @SuppressWarnings("unchecked")
            List<FormPageBo> pages = (List<FormPageBo>) ans;
            if (CollUtil.isNotEmpty(pages)) {
                d.setFormAnswer(SimpleFormAnswer.fromFormPageBos(pages));
            }
        }
        Object paySt = map.get("payAuditStatus");
        if (paySt != null) {
            d.putExtra("支付审核状态", String.valueOf(paySt));
        }
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return userApplyService.searchApplySubject(shId, applySubject, false);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的入会申请已经通过，请进入小程序查看详情。"
                : "您的入会申请未通过，请进入小程序查看详情。";
    }
}
