package com.shy.db.process.pipeline.node;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.process.pipeline.Phase;
import com.shy.db.process.pipeline.ProcessContext;

import org.springframework.stereotype.Component;

/**
 * 材料补充节点处理器。进入时等待用户提交材料，提交后流转。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class MaterialAddHandler extends DefaultNodeHandler {

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.MATERIAL_ADD;
    }

}
