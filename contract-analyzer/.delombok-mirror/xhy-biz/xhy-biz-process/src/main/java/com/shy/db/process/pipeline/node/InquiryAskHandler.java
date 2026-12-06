package com.shy.db.process.pipeline.node;

import com.shy.db.process.pipeline.Phase;

import com.shy.common.process.enums.ProcessNodeTypeEnum;

import org.springframework.stereotype.Component;
import com.shy.db.process.pipeline.ProcessContext;

/**
 * 问询-询问节点处理器。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class InquiryAskHandler extends DefaultNodeHandler {

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.INQUIRY_ASK;
    }

}
