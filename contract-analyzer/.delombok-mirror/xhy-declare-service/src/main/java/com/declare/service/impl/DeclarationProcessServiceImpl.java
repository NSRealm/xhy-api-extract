package com.declare.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.dao.XhyProjectDeclarationResultLogDao;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.dao.XhyProjectNodeVoteDao;
import com.declare.entity.bo.*;
import com.declare.entity.dto.DeclareProcessAuditDto;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.enums.DeclareStaticFieldPool;
import com.declare.service.*;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormBo;
import com.shy.common.client.FormClient;
import com.shy.common.client.ProcessClient;
import com.shy.common.client.VoteClient;
import com.shy.common.dto.FinalCommentVoteGroupDto;
import com.shy.common.dto.FinalCommentVoteInfoDto;
import com.shy.common.enums.DeclareRecordStageStatusEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.common.util.AssertUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 申报流程相关service实现类
 * @author ：ZhaoYuhao
 * @date   ：2025/11/14 16:31
 */
@Service
public class DeclarationProcessServiceImpl implements DeclarationProcessService {

    private static final Logger log = LoggerFactory.getLogger(DeclarationProcessServiceImpl.class);

    @Autowired
    private ProcessClient processClient;
    @Autowired
    private FormClient formClient;
    @Autowired
    private ProjectDeclarationDocTemplateService templateService;
    @Autowired
    private DeclarationFormService declareFormService;
    @Autowired
    private ExpertReviewRoundService reviewRoundService;
    @Autowired
    private XhyProjectDeclareRecordDao declareRecordDao;
    @Autowired
    private ProjectResultTypeService resultTypeService;
    @Autowired
    private ProjectDeclarationService projectDeclarationService;
    @Autowired
    private CommentHistoryService commentHistoryService;

    @Autowired
    private VoteClient voteClient;
    @Autowired
    private XhyProjectNodeVoteDao nodeVoteDao;

    @Override
    public FormBo saveNodeForm(Integer shId, Long declareId, Long nodeId) {
        Integer templateId = validateNodeFormScope(shId, declareId, nodeId);
        // 事务留在流程服务内，远程调用不占用申报库写事务。
        return processClient.saveNodeForm(shId, templateId, nodeId);
    }

    @Override
    public void delNodeForm(Integer shId, Long declareId, Long nodeId) {
        Integer templateId = validateNodeFormScope(shId, declareId, nodeId);
        processClient.delNodeForm(shId, templateId, nodeId);
    }

    /**
     * 申报必须属于当前登录协会，作为流程节点写操作的统一租户校验。
     */
    private void assertDeclarationInShId(Integer shId, Long declareId) {
        XhyProjectDeclarationBo declaration = projectDeclarationService.getDetail(declareId);
        AssertUtils.error(declaration == null || !Objects.equals(shId, declaration.getShId()),
                "项目申报不存在或无操作权限");
    }

    private Integer validateNodeFormScope(Integer shId, Long declareId, Long nodeId) {
        XhyProjectDeclarationBo declaration = projectDeclarationService.getDetail(declareId);
        AssertUtils.error(declaration == null || !Objects.equals(shId, declaration.getShId()),
                "项目申报不存在或无操作权限");
        ProcessNodeBo node = processClient.getNodeByNodeId(nodeId);
        AssertUtils.error(node == null || !Objects.equals(shId, node.getShId())
                || !Objects.equals(declaration.getProcessTemplateId(), node.getTemplateId()),
                "节点不属于当前项目申报");
        AssertUtils.error(!ProcessNodeTypeEnum.supportsNodeForm(node.getType()), "当前节点不支持配置普通表单");
        return declaration.getProcessTemplateId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessNodeBo addProcessNode(DeclareProcessNodeBo processNodeBo) {
        // 先确认申报属于当前登录协会，再调用流程服务建节点
        assertDeclarationInShId(processNodeBo.getShId(), processNodeBo.getDeclareId());
        // 材料补充节点的填报时间窗必须成对且先后合法，避免出现半配置
        validateFillTimeWindow(processNodeBo);
        dealSpecialNode(processNodeBo);
        if (ProcessNodeTypeEnum.supportsNodeForm(processNodeBo.getType())) {
            // 新普通节点先按无表单保存，配置入口统一创建私有表单。
            processNodeBo.setFormId(null);
            processNodeBo.setBackupFormId(null);
        }
        ProcessNodeBo newNode = processClient.addProcessNode(processNodeBo);
        BeanUtil.copyProperties(newNode, processNodeBo);
        dealSpecialNodeAfter(processNodeBo, true);
        return newNode;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProcessNode(DeclareProcessNodeBo processNodeBo) {
        // 先确认申报属于当前登录协会，防止按节点 id 改其他协会的流程
        assertDeclarationInShId(processNodeBo.getShId(), processNodeBo.getDeclareId());
        // 更新时同样校验，防止旧页面/直接调接口绕过前端校验
        validateFillTimeWindow(processNodeBo);
        dealSpecialNode(processNodeBo);
        if (ProcessNodeTypeEnum.supportsNodeForm(processNodeBo.getType())) {
            // 普通配置保存不能从旧请求重新绑定已取消的表单。
            Integer templateId = validateNodeFormScope(processNodeBo.getShId(), processNodeBo.getDeclareId(), processNodeBo.getId());
            processNodeBo.setTemplateId(templateId);
            processClient.updateNodeConfiguration(processNodeBo);
        } else {
            processClient.updateProcessNode(processNodeBo);
        }
        dealSpecialNodeAfter(processNodeBo, false);
    }

    /**
     * 校验材料补充节点的填报时间窗。
     * 只有材料补充节点使用该配置；两个时间必须成对出现，避免出现「只开始不结束」的半配置。
     *
     * @param processNodeBo 节点配置
     */
    private void validateFillTimeWindow(ProcessNodeBo processNodeBo) {
        if (!ProcessNodeTypeEnum.MATERIAL_ADD.getCode().equals(processNodeBo.getType())) {
            return;
        }
        Date startTime = processNodeBo.getStartTime();
        Date endTime = processNodeBo.getEndTime();
        // 都不配置表示不限填报时间，是合法场景
        if (startTime == null && endTime == null) {
            return;
        }
        AssertUtils.error(startTime == null || endTime == null,
                "填报开始时间和结束时间必须同时配置！");
        AssertUtils.error(!startTime.before(endTime), "填报开始时间必须早于结束时间！");
    }

    /**
     * 处理特殊节点逻辑
     */
    private void dealSpecialNode(DeclareProcessNodeBo processNodeBo){
        //获取是否已存在节点
        ProcessNodeBo node = null;
        if(processNodeBo.getId() != null){
            node = processClient.getNodeByNodeId(processNodeBo.getId());
        }
        //专家审批、专家会审节点初始化表单
        if (ProcessNodeTypeEnum.isExpertNode(processNodeBo.getType())) {
            if(node == null || node.getFormId() == null){
                Long formId = formClient.addScoreForm(processNodeBo.getShId(), processNodeBo.getName());
                processNodeBo.setFormId(formId);
            }
        }else if(ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode().equals(processNodeBo.getType())){
            //上传申请表节点
            Long formId = node == null ? null : node.getFormId();
            FormFieldBo fieldInfo = processNodeBo.getDeclareTemplateBo() == null ? null : processNodeBo.getDeclareTemplateBo().getFiledInfo();
            //需要初始化表单和字段 已有表单则更新字段信息
            formId = declareFormService.upsertSingleFieldForm(processNodeBo.getShId(), formId, processNodeBo.getName(),
                    DeclareStaticFieldPool.applyDoc.getFieldProperty(), "申请表格", FormFieldTypeEnum.FILE_UPLOAD, fieldInfo);
            processNodeBo.setFormId(formId);
        }
    }

    /**
     * 后续特殊处理
     */
    public void dealSpecialNodeAfter(DeclareProcessNodeBo processNodeBo, Boolean isSave){
        if(ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode().equals(processNodeBo.getType())
                && processNodeBo.getDeclareTemplateBo() != null && processNodeBo.getDeclareTemplateBo().getTemplateId() != null){
            //上传申报表节点
            //关联模板则需要新增 流程节点-模板的关联记录
            XhyProjectDeclarationDocTemplateNodeBo templateNodeBo = new XhyProjectDeclarationDocTemplateNodeBo();
            templateNodeBo.setShId(processNodeBo.getShId());
            templateNodeBo.setDeclarationId(processNodeBo.getDeclareId());
            templateNodeBo.setNodeId(processNodeBo.getId());
            templateNodeBo.setTemplateId(processNodeBo.getDeclareTemplateBo().getTemplateId());
            templateService.addNodeTemplateRelation(templateNodeBo);
        }else if(ProcessNodeTypeEnum.FINAL_COMMENT.getCode().equals(processNodeBo.getType())){
            //终评节点
            //初始化默认的评审结果
            resultTypeService.initDefaultType(processNodeBo.getShId(), processNodeBo.getDeclareId(), processNodeBo.getId());
        }else if(ProcessNodeTypeEnum.INQUIRY_ASK.getCode().equals(processNodeBo.getType())){
            //问询节点
            //创建询问节点后 还需要创建回答节点
            if(isSave){
                DeclareProcessNodeBo ansNode = new DeclareProcessNodeBo();
                BeanUtil.copyProperties(processNodeBo, ansNode);
                ansNode.setName(processNodeBo.getName() + "(回复)");
                ansNode.setRejectId(processNodeBo.getId());
                ansNode.setId(null);
                // 问询与回复是不同节点，不沿用同一张私有表单。
                ansNode.setFormId(null);
                ansNode.setBackupFormId(null);
                ansNode.setSortOrder(processNodeBo.getSortOrder()+1);
                ansNode.setType(ProcessNodeTypeEnum.INQUIRY_ANSWER.getCode());
                ansNode.setOperatorId(Collections.singletonList("0"));
                ansNode.setApprovers(Collections.singletonList(ProcessUserTypeEnum.APPLY_USER.getProcessUserBo()));
                ProcessNodeBo newNode = processClient.addProcessNode(ansNode);
                //更新询问节点的通过节点为问答节点
                processNodeBo.setPassId(newNode.getId());
                processNodeBo.setTemplateId(null);
                processClient.updateProcessNode(processNodeBo);
            }
        }
    }

    /**
     * 流程模版节点
     */
    @Override
    public List<DeclareProcessNodeBo> getNodesByTemplateId(Integer shId, Integer templateId, List<String> nodeType){
        //获取流程节点
        List<ProcessNodeBo> expertNodes = processClient.getNodesByTemplateId(shId, templateId, nodeType);
        if(CollUtil.isEmpty(expertNodes)){
            return new ArrayList<>();
        }
        //获取流程相关的模板
        List<Long> nodeIds = expertNodes.stream()
                .filter(e -> ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode().equals(e.getType()))
                .map(ProcessNodeBo::getId).collect(Collectors.toList());
        if(CollUtil.isEmpty(nodeIds)){
            return expertNodes.stream().map(e -> {
                DeclareProcessNodeBo nodeBo = new DeclareProcessNodeBo();
                BeanUtil.copyProperties(e, nodeBo);
                return nodeBo;
            }).collect(Collectors.toList());
        }
        Map<Long, XhyProjectDeclarationDocTemplateBo> nodeTemplateMap = templateService.getByNodeIds(nodeIds);

        List<DeclareProcessNodeBo> nodeBos = new ArrayList<>();
        for (ProcessNodeBo node : expertNodes) {
            //节点相关的模板
            XhyProjectDeclarationDocTemplateBo template = nodeTemplateMap.get(node.getId());
            FormFieldBo fieldBo = null;
            if(node.getFormId() != null){
                //节点对应的存放申报表的字段
                List<FormFieldBo> fields = formClient.getFields(shId, node.getFormId(), false);
                fieldBo = fields.stream().filter(e -> DeclareStaticFieldPool.applyDoc.getFieldProperty().equals(e.getFieldProperty())).findFirst().orElse(null);
            }
            DeclareProcessNodeBo nodeBo = new DeclareProcessNodeBo();
            BeanUtil.copyProperties(node, nodeBo);
            nodeBo.setDeclareTemplateBo(new DeclareProcessTemplateBo(template, fieldBo));
            nodeBos.add(nodeBo);
        }
        return nodeBos;
    }

    /**
     * 秘书处结束流程
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finish(DeclareProcessAuditDto processAuditDto, Long userId){
        // 结束流程前先校验申报记录与结果类型归属，避免流程已结束才发现越权
        XhyProjectDeclareRecord recordBo = declareRecordDao.findById(processAuditDto.getRecordId());
        AssertUtils.error(recordBo == null || !Objects.equals(recordBo.getShId(), processAuditDto.getShId()),
                "申报记录不存在或无操作权限");
        Long resultTypeId = null;
        if(processAuditDto.getResultTypeId() != null){
            XhyProjectDeclarationResultTypeBo typeBo = resultTypeService.findById(processAuditDto.getResultTypeId());
            AssertUtils.error(typeBo != null && !Objects.equals(typeBo.getShId(), processAuditDto.getShId()),
                    "评选结果类型不存在或无操作权限");
            if(typeBo != null){
                resultTypeId = typeBo.getId();
            }
        }
        // 结果类型无效时一并清空，避免把不存在/越权的 typeId 继续传给流程服务
        processAuditDto.setResultTypeId(resultTypeId);

        //调用流程服务结束流程
        processClient.finish(processAuditDto, userId);

        //修改申报记录结果
        //如果关联了主申报，将申报状态变成终止，与未通过区分开
        if (recordBo.getRefId() != null && recordBo.getRefId() > 0) {
            recordBo.setStatus(DeclareRecordStageStatusEnum.STOP.getValue());
        }

        declareRecordDao.updateById(recordBo);
        if (resultTypeId != null) {
            projectDeclarationService.setDeclareResult(Collections.singletonList(recordBo.getId()), resultTypeId, null);
        }

        //关闭所有评审轮次
        reviewRoundService.closeAllRound(processAuditDto.getRecordId());
    }

}
