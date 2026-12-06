package com.declare.service;

import com.declare.entity.bo.DeclareProcessNodeBo;
import com.shy.common.bo.FormBo;
import com.declare.entity.dto.DeclareProcessAuditDto;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.vo.ProcessNodeUserVo;

import java.util.List;

/**
 * 申报流程相关service
 */
public interface DeclarationProcessService {

    /** 配置时优先恢复原表单，首次配置才创建私有表单。 */
    FormBo saveNodeForm(Integer shId, Long declareId, Long nodeId);

    /** 取消仅暂存引用，不删除定义和历史数据。 */
    void delNodeForm(Integer shId, Long declareId, Long nodeId);

    /**
     * 增加流程节点
     */
    ProcessNodeBo addProcessNode(DeclareProcessNodeBo processNodeBo);

    /**
     * 更新流程节点
     */
    void updateProcessNode(DeclareProcessNodeBo processNodeBo);

    /**
     * 根据模板id获取流程节点
     */
    List<DeclareProcessNodeBo> getNodesByTemplateId(Integer shId, Integer templateId, List<String> nodeType);

    /**
     * 秘书处结束流程
     */
    void finish(DeclareProcessAuditDto processAuditDto, Long userId);

}
