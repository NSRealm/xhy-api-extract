package com.shy.db.process.metadata;

import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.dao.XhyOfficialDocumentMapper;
import com.shy.db.entity.XhyOfficialDocument;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公文流程元数据：只提供待办/我的申请/流程详情需要的**标题、搜索、结果文案**。
 * <p>
 * 不承担正文展示：正文与附件在公文详情页（{@code /admin/document/detail}）看，
 * 引擎侧拿到整份 HTML 只会让待办列表变重。
 */
@Component
public class DocumentMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private XhyOfficialDocumentMapper documentMapper;

    @Override
    public int processType() {
        return ProcessTypeEnum.DOCUMENT_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        Map<Long, String> result = new HashMap<>(Math.max(4, subjectIds == null ? 0 : subjectIds.size()));
        if (subjectIds == null || subjectIds.isEmpty()) {
            return result;
        }
        // 待办列表一页多条：逐个 selectByPrimaryKey 就是循环查库，这里按 id 集合批量取
        Map<Long, XhyOfficialDocument> map = selectDocuments(shId, subjectIds);
        for (Long subjectId : subjectIds) {
            XhyOfficialDocument document = map.get(subjectId);
            if (document != null) {
                // 待办上显示"文号 标题"，让审批人一眼认出是哪份公文
                result.put(subjectId, joinSubject(document));
            }
        }
        return result;
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        XhyOfficialDocument document = documentMapper.selectByPrimaryKey(process.getSubjectId());
        if (document == null) {
            return;
        }
        ProcessApplyDigest digest = detail.getApplyDigest();
        digest.putExtra("公文类型", "公文发文");
        digest.putExtra("发文字号", StringUtils.defaultString(document.getDocNo()));
        digest.putExtra("公文标题", StringUtils.defaultString(document.getTitle()));
        digest.putExtra("落款机关", StringUtils.defaultString(document.getSignOrg()));
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return documentMapper.searchProcessIdsByApplySubject(shId, StringUtils.trimToEmpty(applySubject));
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        // 一期不发业务通知（接收方是 console 管理员，靠「申请记录」自己看），这里只为引擎完整性
        return auditStatus == 1 ? "您的公文已签发" : "您的公文未通过";
    }

    private String joinSubject(XhyOfficialDocument document) {
        String docNo = StringUtils.defaultString(document.getDocNo());
        String title = StringUtils.defaultString(document.getTitle());
        return StringUtils.isBlank(docNo) ? title : docNo + " " + title;
    }

    /**
     * 批量取公文：**必须带 shId + deleted**（租户与软删是硬规则，不能只按 id 集合捞）。
     * 数量小（一页 10~50 条），一次 andIn 足够，不需要 BatchExecutor。
     */
    private Map<Long, XhyOfficialDocument> selectDocuments(Integer shId, List<Long> subjectIds) {
        ZPExample example = new ZPExample(XhyOfficialDocument.class);
        example.and().andIn("id", subjectIds)
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", false);
        List<XhyOfficialDocument> list = documentMapper.selectByExample(example);
        Map<Long, XhyOfficialDocument> map = new HashMap<>(Math.max(4, list.size()));
        for (XhyOfficialDocument document : list) {
            map.put(document.getId(), document);
        }
        return map;
    }
}
