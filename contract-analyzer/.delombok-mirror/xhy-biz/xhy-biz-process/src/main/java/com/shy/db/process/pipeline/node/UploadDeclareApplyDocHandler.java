package com.shy.db.process.pipeline.node;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.process.pipeline.Phase;
import com.shy.db.process.pipeline.ProcessContext;

import org.springframework.stereotype.Component;

/**
 * 上传申报表节点处理器。进入时等待用户上传，提交后流转。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class UploadDeclareApplyDocHandler extends DefaultNodeHandler {

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC;
    }

}
