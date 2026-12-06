package com.shy.db.process.pipeline.node;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.process.pipeline.Phase;
import com.shy.db.process.pipeline.ProcessContext;

import org.springframework.stereotype.Component;

/**
 * 上传登记表节点处理器。进入时等待用户上传扫描件，提交后流转。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class UploadApplyScanResourceHandler extends DefaultNodeHandler {

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.UPLOAD_APPLY_SCAN_RESOURCE;
    }

}
