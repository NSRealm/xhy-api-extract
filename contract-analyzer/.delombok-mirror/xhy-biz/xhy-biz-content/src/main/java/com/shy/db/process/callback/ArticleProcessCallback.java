package com.shy.db.process.callback;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.client.DeclareClient;
import com.shy.common.client.InfoAuditClient;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.vo.DeclareRecordVo;
import com.shy.db.entity.XhyGlobalProcessConfig;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 项目申报流程回调（补充 getBizInfo 效果：审批前置 auditCompany）。
 * <p>
 * 注意：审批通过/驳回的副作用已由 {@code BusinessCallbackListener} 直连 Feign 处理，
 * 本类只覆写 {@link #prepareAuditDto}。
 *
 * @author lxl
 * @since 2026-06-16
 */
@Component
public class ArticleProcessCallback implements ProcessCallbackSpi {

    @Resource
    private InfoAuditClient infoAuditClient;

    @Override
    public int processType() {
        return ProcessTypeEnum.ARTICLE_AUDIT.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        infoAuditClient.auditArticle(subjectId.intValue(), 1, "");
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        infoAuditClient.auditArticle(subjectId.intValue(), -1, remark);
    }

}
