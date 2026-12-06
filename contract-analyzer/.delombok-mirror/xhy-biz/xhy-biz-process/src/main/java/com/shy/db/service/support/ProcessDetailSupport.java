package com.shy.db.service.support;

import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.process.pipeline.meta.ProcessMetadataRegistry;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 流程详情组装支撑：只依赖 ProcessMetadataRegistry（按流程类型取 Provider 填申请摘要）。
 * <p>
 * 原先 ProcessInstanceService.processDetail 依赖 ProcessApplicationService.processDetail，
 * 使实例服务与管道编排服务互注成环（pipeline → registry → handler → processService → instanceService → app）；
 * 组装逻辑下沉到本类后，两侧共用一份实现且不再互相依赖（xhy Bean 循环依赖治理 #4049 环2）。
 */
@Component
public class ProcessDetailSupport {

    @Resource
    private ProcessMetadataRegistry metadataRegistry;

    /**
     * 组装流程详情（process 为空时返回空明细，由调用方保证非空）
     */
    public ProcessDetail processDetail(XhyProcess process, Long userId) {
        ProcessDetail detail = new ProcessDetail();
        detail.setProcessType(process.getProcessType());
        detail.setProcessId(process.getId());
        detail.setApplyDigest(new ProcessApplyDigest());

        ProcessMetadataProvider provider = metadataRegistry.get(process.getProcessType());
        if (provider != null) {
            provider.fillApplyDigest(process, detail);
        }
        return detail;
    }
}
