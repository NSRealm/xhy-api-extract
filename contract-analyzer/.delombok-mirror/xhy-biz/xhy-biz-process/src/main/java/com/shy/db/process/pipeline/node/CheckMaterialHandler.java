package com.shy.db.process.pipeline.node;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.process.pipeline.Phase;
import com.shy.db.process.pipeline.ProcessContext;

import org.springframework.stereotype.Component;

/**
 * 材料审核节点处理器。ENTRY 初始化操作人并等待；AUDIT 后流转。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class CheckMaterialHandler extends DefaultNodeHandler {

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.CHECK_MATERIAL;
    }

}
