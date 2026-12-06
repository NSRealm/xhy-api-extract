package com.shy.db.process.metadata;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.client.DeclareClient;
import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.dto.SimpleFormAnswer;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.vo.DeclareRecordVo;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 项目申报元数据。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class ProjectDeclareMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private DeclareClient declareClient;

    @Override
    public int processType() {
        return ProcessTypeEnum.PROJECT_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return declareClient.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        DeclareRecordVo record = declareClient.recordDetail(process.getSubjectId());
        if (record == null) {
            return;
        }
        ProcessApplyDigest d = detail.getApplyDigest();
        d.putExtra("申报标题", record.getTitle());
        d.putExtra("项目名称", record.getProjectName());
        if (CollUtil.isNotEmpty(record.getFormPages())) {
            d.setFormAnswer(SimpleFormAnswer.fromFormPageBos(record.getFormPages()));
        }
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return declareClient.searchApplySubject(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的项目申报申请已经通过，请进入小程序查看详情。"
                : "您的项目申报申请未通过，请进入小程序查看详情。";
    }
}
