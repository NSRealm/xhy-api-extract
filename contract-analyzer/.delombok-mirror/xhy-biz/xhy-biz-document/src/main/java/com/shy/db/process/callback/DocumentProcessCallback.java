package com.shy.db.process.callback;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.service.DocumentService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 公文发文流程回调。
 * <p>
 * ⚠️ 本类与流程**同事务**执行（{@code ProcessEventCoordinator} 是同步 {@code @EventListener}），
 * 因此只能做业务状态写，**禁止**在这里渲染 HTML / 上传 COS / 调爱签 —— 出件与盖章分别由
 * {@code DocumentPdfListener}（事务提交后）与盖章服务负责。
 */
@Component
public class DocumentProcessCallback implements ProcessCallbackSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DocumentProcessCallback.class);
    @Resource
    private DocumentService documentService;

    @Override
    public int processType() {
        return ProcessTypeEnum.DOCUMENT_APPLY.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        // 含管理员「强制结束并通过」：finishManually 在 auditStatus==1 时也发 ApprovedEvent，且不限 processType
        documentService.updateApprovedFromProcess(shId, subjectId);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        documentService.updateRejectedFromProcess(shId, subjectId);
    }

    /**
     * 驳回到开始节点：**状态不变（仍签发中）**。
     * 当前环节由 {@code ProcessUserBo} 现算，没有任何字段需要回写，所以这里是空实现。
     */
    @Override
    public void onRejectToApply(Long subjectId, String remark) {
        log.info("公文被驳回至开始节点，状态保持不变 docId={}", subjectId);
    }

    @Override
    public void onCancelled(Long subjectId) {
        // 撤回：回草稿并清 processId（与接口 6 的预期一致）
        documentService.updateCancelledFromProcess(subjectId);
    }
}
